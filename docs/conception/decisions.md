# Décisions de conception

## 1. Transaction (« tout ou rien »)

La transaction s'ouvre avant la validation des lignes dans `VenteService` et se termine par un commit ou un rollback au sein de ce même service. C'est la seule couche qui orchestre l'ensemble de l'opération métier (vente, lignes de vente et mouvements de stock) comme un bloc atomique, tandis qu'un Repository n'agit que sur sa table et qu'un Controller ne porte aucune logique métier.

La même règle vaut pour l'annulation d'une vente : le changement de statut et les mouvements `ANNULATION_VENTE` sont écrits dans une seule transaction du Service.

## 2. Stock : calculé, jamais stocké

Le stock se calcule à partir des mouvements : `ENTREE + ANNULATION_VENTE - SORTIE` (quantités toujours positives, le signe est porté par le type). Le `MouvementRepository` calcule le stock disponible, et le `VenteService` le compare à la quantité demandée : règle « stock disponible supérieur ou égal à la quantité ».

**Pourquoi pas un attribut `stock` dans `Produit` :**
Si une vente est enregistrée mais que l'attribut `stock` n'est pas mis à jour (ou qu'un mouvement est oublié), l'attribut diverge de la réalité : le système peut afficher un stock erroné, autoriser une vente impossible ou fausser les alertes de rupture, sans permettre d'identifier l'origine de l'écart. **Exemple : le champ dit 10, les mouvements disent 7, et on ne sait pas lequel croire.** Calculer le stock à partir des mouvements et conserver l'historique garantit une traçabilité complète (chaque mouvement a une date, un type et une ligne d'origine), permet d'auditer ou de recalculer le solde à tout moment, et évite toute double source de vérité entre un champ mutable et le journal des mouvements.

## 3. Doublons dans un panier

Les quantités d'un même produit sont cumulées avant le contrôle du stock.

**Message d'erreur de stock :**
Le message affiche la quantité cumulée demandée pour ce produit dans le panier, et non la quantité d'une ligne isolée, car la validation porte sur le besoin total du produit. **Afficher la quantité d'une seule ligne serait trompeur : l'utilisateur lirait « demandé : 4, disponible : 5 », constaterait que 4 ≤ 5 et jugerait le refus faux.**

*Exemple chiffré :* un produit « Twix » dispose d'un stock disponible de **5** unités. Le panier contient deux lignes pour ce même produit : une ligne de **3** unités et une ligne de **4** unités. Le cumul demandé est de **7** unités (`3 + 4`). Comme 7 est supérieur à 5, la vente est refusée avec le message : `Stock insuffisant pour le produit Twix (demandé : 7, disponible : 5)`.

## 4. Concurrence

Si deux ventes simultanées lisent toutes deux « stock = 5 » et demandent chacune 4 unités, les deux contrôles passent (5 ≥ 4) et les deux transactions écrivent chacune une sortie de 4 : le stock réel devient négatif (5 − 4 − 4 = −3), ce qui viole la règle de stock positif ou nul. C'est une situation de course (*race condition*) : chaque vente a pris une décision correcte sur une information devenue fausse entre-temps.

Il en découle que le stock lu doit rester valable entre sa lecture et l'écriture des mouvements : une seconde vente ne doit pas pouvoir valider une sortie sur la base d'un solde déjà en cours de consommation par la première. **La technique (verrou en base ou contrôle à l'écriture) sera choisie à l'étape PostgreSQL ; en mémoire et en mono-utilisateur, le problème ne se pose pas encore.**

## 5. Coût unitaire figé

La valeur `coutUnitaire` est copiée dans la ligne de vente au moment de l'encaissement afin de figer le coût d'achat historique et de garantir le calcul de la marge même si les futurs approvisionnements évoluent.

## 6. Annulation

L'annulation passe le statut de la vente à `ANNULEE` et crée des mouvements `ANNULATION_VENTE` qui réintègrent le stock, sans supprimer l'historique. Une vente annulée n'est comptée ni dans le chiffre d'affaires ni dans la marge.

## 7. Exceptions

- `ExceptionMetier` (étend `RuntimeException`) : violation d'une règle métier. Elle est non vérifiée, donc pas de `throws` à propager dans les couches. Elle sera traduite en réponse HTTP 400 en un seul endroit.
- `IllegalStateException` (`setId` sur un produit déjà identifié) et `IllegalArgumentException` (`save` d'un produit à l'`id` inconnu du dépôt, `setId` avec une valeur ≤ 0) :
  ces cas sont provoqués par **le code** (appeler `setId` deux fois, passer un `id` ≤ 0, appeler `save` avec un `id` absent du dépôt), et non par un utilisateur de la boutique, dont les erreurs de saisie déclenchent `ExceptionMetier`. Lorsqu'une telle exception survient, il s'agit d'un bug : elle ne doit pas être masquée en erreur métier (HTTP 400), mais remonter comme une erreur interne (**HTTP 500**) avec une trace complète dans les logs, afin de diagnostiquer et corriger.

## 8. Identifiant

L'`id` est attribué par le dépôt au `save` (compteur en mémoire), puis par la base de données avec PostgreSQL. **`0` est la valeur par défaut d'un produit neuf et signifie « pas encore enregistré » ; ce n'est pas une valeur qu'on peut affecter (`setId(0)` est refusé).** `setId` n'accepte qu'une seule affectation.

## 9. Dépôt : interface + implémentation en mémoire

La feuille de route impose d'abord un stockage en mémoire, puis JDBC. L'interface `ProduitRepository` est le contrat commun, ce qui permet de tester le Service sans base de données.

**Limite du contrat :**
L'interface garantit uniquement **la signature** des méthodes (noms, types des paramètres, types de retour), et non leur comportement (par exemple : attribuer un `id` à partir de 1, rejeter un `id` inconnu dans `save`, renvoyer `Optional.empty()` plutôt que `null`, ne retourner que les produits actifs dans `findActifs()`). Ce sont les **tests**, notamment un jeu de tests de contrat exécuté sur chaque implémentation (mémoire puis JDBC), qui protègent le comportement. **Exemple : un dépôt JDBC qui oublierait d'attribuer l'`id` dans `save` respecterait l'interface, mais ferait échouer le test 1.**