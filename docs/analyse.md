# Phase 1 : Analyse du projet StockPro

## Description du projet

- **Contexte :** Une boutique gère son stock sur papier.
- **Problème :** Elle ne sait pas en temps réel ce qui reste en rayon, découvre les ruptures trop tard et ne connaît pas sa marge réelle.
- **Objectif :** Une application qui permet de gérer les produits, d'enregistrer les ventes et les approvisionnements, d'alerter en cas de seuil de rupture atteint, et de calculer la marge réelle.
- **Acteurs :** Gérant (accès complet au système) et vendeur (consultation des alertes, consulter le stock et vente).
- **Périmètre V1 :** Produit, fournisseur, approvisionnement, vente, annulation, alerte, rapport. En V1, il n’y a ni compte ni rôle appliqué par le code. Gérant et vendeur décrivent seulement qui utilise quelles fonctionnalités. Les rôles et l’authentification sont prévus en V2.
- **Hors V1 :** Authentification, multi-boutique, paiement en ligne.

## User stories

### US01 : Gérer les produits

_En tant qu'utilisateur, je veux ajouter, modifier ou désactiver/réactiver un produit afin de garder mon catalogue à jour._

#### Critères d'acceptation :

1. **Succès (Ajout) :** Étant donné un utilisateur, quand il ajoute « Chocolat Twix » (prix : 2000 F, seuil : 8), alors le produit est créé avec un stock à 0 et un statut actif.
2. **Refus (Valeurs invalides) :** Étant donné un utilisateur, quand il ajoute ou modifie un produit avec un nom vide, un prix inférieur ou égal à 0 ou un seuil négatif, alors l'action est refusée avec le message correspondant : « Le nom du produit ne peut pas être vide. », « Le prix doit être supérieur à 0. » ou « Le seuil ne peut pas être négatif. »
3. **Seuil d'alerte à zéro (Autorisé) :** Étant donné un produit de seuil 0 et de stock 3, il n'apparaît pas dans les alertes. Quand son stock passe à 0, il apparaît.
4. **Masquage d'interface (Produit désactivé) :** Si un produit possède un statut désactivé, il est automatiquement masqué des listes de sélection pour les nouvelles ventes afin d'éviter toute erreur opérationnelle (le refus strict au niveau du traitement s'applique également).
5. **Désactivation et intégrité :** Étant donné un produit actif, quand je le désactive, alors son statut passe à désactivé et son stock ainsi que son historique restent inchangés.
6. **Refus de suppression :** Un produit n'est jamais supprimé physiquement, quel que soit son historique (ventes, approvisionnements ou mouvements de stock) ; seule sa désactivation est possible afin de préserver l'intégrité référentielle.
7. **Réactivation :** Étant donné un produit désactivé, quand l'utilisateur le réactive, alors son statut redevient actif et il redevient disponible pour les ventes et la consultation des stocks.
### US02 : Enregistrer un approvisionnement

_En tant qu'utilisateur, je veux enregistrer un approvisionnement afin d'augmenter mon stock et d'actualiser le dernier prix d'achat._

#### Critères d'acceptation :

1. **Succès et mouvement** : Étant donné un produit « Sucre » (stock : 10, dernier prix d’achat : 400 F), quand l’utilisateur enregistre un approvisionnement valide de 50 unités au prix de 450 F, alors le stock passe à 60, le dernier prix d’achat passe à 450 F, et un mouvement de type ENTRÉE (quantité : 50, date de l’enregistrement) est créé, lié à la ligne d’approvisionnement qui porte le prix de 450 F.
2. **Refus (Quantité invalide) :** Si la quantité approvisionnée est inférieure ou égale à 0, l'approvisionnement est refusé avec un message d'erreur et le stock reste inchangé.
3. **Refus (Fournisseur inexistant) :** Si l'identifiant du fournisseur indiqué n'existe pas, l'approvisionnement est refusé avec le message : « Le fournisseur est inexistant ».
4. **Refus (Prix d'achat invalide) :** Si le prix d'achat est inférieur ou égal à 0, l'approvisionnement est refusé avec le message : « Le prix d'achat doit être supérieur à 0 ».
5. **Refus (Produit inexistant) :** Si l'identifiant du produit ciblé n'existe pas dans le système, l'approvisionnement est refusé avec le message : « Produit introuvable ».
6. **Produit désactivé :** Il est interdit d'approvisionner un produit désactivé (l'action est refusée).

### US03 : Enregistrer une vente

_En tant qu'utilisateur, je veux enregistrer une vente multi-articles pour déduire les stocks, calculer le total, et figer les coûts unitaires afin de garantir le calcul sécurisé et immuable de la marge réelle._

#### Critères d'acceptation :

1. **Succès multi-lignes :** Étant donné un produit « Twix » (stock de départ : 10, prix de vente : 2000 F) et un produit « Autre Produit » (stock de départ : 10, prix de vente : 1500 F), quand l'utilisateur valide une vente comportant 2 Twix et 3 Autre Produit, alors le total est de **8500 F**, les stocks physiques passent respectivement à 8 et 7, et deux mouvements de stock de type `SORTIE` sont créés.
2. **Quantité invalide (Refus) :** Si la quantité commandée est inférieure ou égale à 0 pour une ligne du panier, l'enregistrement est refusé avec le message : « La quantité vendue doit être supérieure à zéro ».
3. **Produit désactivé (Refus) :** Si l'un des produits sélectionnés possède un statut désactivé, la vente est refusée avec le message : « Impossible de vendre un produit désactivé ».
4. **Stock insuffisant (Refus précis) :** Si la quantité demandée dépasse le stock disponible, la vente est refusée avec le format : « Stock insuffisant pour le produit [Nom] (demandé : X, disponible : Y) ».
5. **Panier vide (Refus) :** Si le panier ne contient aucune ligne, la vente est refusée avec le message : « Une vente doit contenir au moins une ligne ».
6. **Figeage des données :** À la validation de la vente, le dernier prix d'achat du produit au moment de la vente est copié dans le champ `coutUnitaire` de chaque ligne de vente, et le prix de vente y est également figé. _Exemple chiffré :_ coût d'achat à 1200 F, prix de vente à 2000 F, quantité de 2 -> Marge calculée = (2000 - 1200) x 2 = 1600F. Ces valeurs ne changeront jamais après la validation.
7. **Atomicité (« Tout ou rien ») :** La vente est une transaction atomique. _Exemple :_ Étant donné Twix (stock : 10) et Autre Produit (stock : 2), quand l'utilisateur tente de vendre 2 Twix et 5 Autre Produit, alors la vente est refusée, le stock de Twix reste à 10, et aucun mouvement n'est créé.
8. **Impact sur les rapports :** Une vente dont le statut est `ANNULEE` est exclue du calcul du chiffre d'affaires et de la marge totale.

### US04 : Annuler une vente

_En tant qu'utilisateur, je veux annuler une vente existante afin que le stock soit rétabli, que la vente passe au statut ANNULEE et qu'elle soit exclue des rapports._

#### Critères d'acceptation :

1. **Règle générale :** Tout refus d'annulation laisse la vente, le stock et les mouvements inchangés.
2. **Succès et multi-lignes :** Étant donné une vente au statut `VALIDEE` de 2 Twix (stock actuel : 8), quand l'utilisateur l'annule, alors le statut de la vente passe à **ANNULEE**, le stock est rétabli à 10, et un mouvement inverse de type `ANNULATION_VENTE` est créé pour chaque ligne.
3. **Refus (Vente inexistante) :** Tenter d'annuler une référence de vente qui n'existe pas entraîne un refus.
4. **Refus (Double annulation) :** Tenter d'annuler une vente déjà au statut `ANNULEE` entraîne un refus, et le stock n'est pas rétabli une seconde fois.

### US05 : Alerte de rupture

_En tant qu'utilisateur, je veux voir la liste des produits actifs dont le stock est inférieur ou égal au seuil d'alerte, afin d'anticiper les ruptures._

#### Critères d'acceptation :

1. **Limite exacte (Stock = Seuil) :** Un produit dont le stock est strictement égal à son seuil d'alerte apparaît dans la liste des alertes.
2. **Stock supérieur (Absence) :** Un produit dont le stock est supérieur à son seuil d'alerte n'apparaît pas dans la liste.
3. **Exclusion des désactivés :** Un produit dont le statut est désactivé n'apparaît jamais dans les alertes de rupture, même si son stock est égal ou inférieur à son seuil.
4. **Liste vide :** Si aucun produit n'atteint ou ne franchit son seuil d'alerte, le système affiche un message clair indiquant qu'aucune alerte de rupture n'est en cours.

### US06 : Gérer les fournisseurs

_En tant qu'utilisateur, je veux ajouter un fournisseur pour associer mes approvisionnements à une source d'achat._

#### Critères d'acceptation :

1. **Succès (Ajout) :** Étant donné un utilisateur, quand il ajoute un fournisseur avec un nom valide, alors le fournisseur est créé avec succès.
2. **Refus (Nom vide) :** Si l'utilisateur tente d'enregistrer un fournisseur sans nom ou avec un nom vide, l'action est refusée avec le message : « Le nom du fournisseur ne peut pas être vide ».

### US07 : Rapports de vente

_En tant qu'utilisateur, je veux consulter le chiffre d'affaires et la marge sur une période donnée afin de piloter l'activité financière de la boutique._

#### Critères d'acceptation :

1. **Succès et calcul chiffré :** Étant donné une période donnée comportant trois ventes :

- Vente 1 (US03) : (coût Twix : 1200 F, coût Autre Produit : 1000 F) : CA = (2000 − 1200) × 2 + (1500 − 1000) × 3 = 1600 + 1500 = 3100 F,
- Vente 2 : CA de 4000 F et marge de 1600 F,
- Vente 3 (annulée) : CA de 2000 F,
  Le système calcule et affiche un chiffre d'affaires total de **12500 F** (8500 + 4000) et une marge cumulée de **4700 F** (3100 + 1600). La vente annulée est totalement exclue des totaux.

2. **Exclusion des ventes annulées :** Une vente dont le statut est `ANNULEE` est exclue du calcul du chiffre d'affaires et de la marge totale.

### US08 : Consulter le stock

_En tant qu'utilisateur, je veux consulter la liste des produits actifs avec leur niveau de stock, afin de savoir immédiatement si les articles sont disponibles à la vente ou nécessitent un réapprovisionnement._

#### Critères d'acceptation :

1. **Affichage du stock pour un produit actifet gestion du stock nul :**
   Étant donné un produit actif dont le stock est épuisé (ex: stock à 0), quand l'utilisateur consulte la liste des stocks, alors le produit s'affiche explicitement avec la valeur 0 pour indiquer clairement sa rupture.

2. **Mise à jour dynamique après annulation :**
   Étant donné un produit dont la vente de 3 unités a fait passer le stock à 5, quand une vente de 3 unités de ce produit est annulée, alors le mouvement d'annulation met à jour le solde et la consultation doit afficher un stock actualisé de 8 unités.

3. **Exclusion des produits désactivés (Produit désactivé) :**
   Étant donné un catalogue contenant des produits actifs et des produits désactivés, quand l'utilisateur consulte la liste générale des stocks, alors seuls les produits ayant un statut actif apparaissent dans la liste ; les produits désactivés sont masqués. (Décision : le stock d'un produit désactivé n'est pas consultable en V1, même s'il lui reste un stock physique).

4. **Gestion de la liste vide :**
   Étant donné un catalogue qui ne contient aucun produit actif, quand l'utilisateur consulte la liste des stocks, alors un message indique clairement qu'aucun produit n'est disponible.

## Règles métier

- **Stock non négatif :** On ne peut pas vendre un produit dont on ne dispose pas en rayon.
- **Statuts de vente :** Une vente a deux statuts possibles : `VALIDEE` (à l'enregistrement) et `ANNULEE` (après annulation).
- **Prix figé à la vente :** Le prix de vente et le dernier prix d'achat sont figés au moment exact de la transaction pour empêcher que la modification future des tarifs ne fausse rétroactivement le calcul de la marge et du chiffre d'affaires.
- **Intégrité référentielle (Produit désactivé, jamais supprimé) :** Une ligne de vente référence un produit. Si l'on supprimait physiquement le produit, l'historique pointerait vers le vide et casserait les mouvements et lignes qui y font référence. C'est pourquoi un produit n'est jamais supprimé mais seulement désactivé (statut désactivé).
- **Règle d'annulation :**

1. Le statut de la vente passe à `ANNULEE`. Elle reste conservée dans l'historique.
2. Un mouvement de stock de type `ANNULATION_VENTE` est créé pour chaque ligne, lié à la vente, avec la quantité restituée.
3. Le stock de chaque produit augmente de la quantité de la ligne.
4. Une vente déjà annulée ne peut pas être annulée à nouveau : l'action est refusée.
5. Une vente annulée n'est plus comptée dans le chiffre d'affaires ni dans la marge.

- **Règle d'ancienneté d'annulation (V1) :** Pour la V1, l'annulation d'une vente est autorisée sans limite de temps.
- **Coût de revient (V1) :** Le coût retenu est le dernier prix d'achat. À chaque vente, il est copié dans la ligne de vente (`coutUnitaire`) à côté du prix de vente (`prixUnitaire`).
  Marge = (prixUnitaire - coutUnitaire) \* quantité. Ces valeurs ne changent jamais après la vente. Limite connue : approximation quand plusieurs lots coexistent ; le CUMP est prévu en V2.

## Prévu en V2

- **Restriction de rôle et authentification :** Étant donné un utilisateur connecté avec le rôle vendeur, quand il tente d'ajouter ou de modifier un produit, alors l'action est refusée avec le message : « Vous n'êtes pas autorisé à effectuer cette action ».
- **Méthode CUMP :** Introduction du Coût Unitaire Moyen Pondéré pour la valorisation et le calcul analytique de la marge en multi-lots.
- **Rapports avancés :** Analyse détaillée des produits les plus vendus.
- **Catégories :** La gestion des catégories est exclue du périmètre V1 pour garder un modèle simple et sera ajoutée en V2.

## Tableau de suivi de la Phase 1

| US       | Titre                            | Statut |
| -------- | -------------------------------- | ------ |
| **US01** | Gérer les produits               | Validé |
| **US02** | Enregistrer un approvisionnement | Validé |
| **US03** | Enregistrer une vente            | Validé |
| **US04** | Annuler une vente                | Validé |
| **US05** | Alerte de rupture                | Validé |
| **US06** | Gérer les fournisseurs           | Validé |
| **US07** | Rapports de vente                | Validé |
| **US08** | Consulter le stock               | Validé |
