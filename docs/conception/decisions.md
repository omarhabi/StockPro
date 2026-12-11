# Décisions de conception — US03 : Enregistrer une vente (StockPro V1)

1. Transaction (« tout ou rien »)

La transaction s'ouvre avant la validation des lignes dans VenteService et se termine par un commit ou un rollback au sein de ce même service. C'est la seule couche qui orchestre l'ensemble de l'opération métier (vente, lignes de vente et mouvements de stock) comme un bloc atomique, tandis qu'un Repository n'agit que sur sa table et qu'un Controller ne porte aucune logique métier. 2. Stock : calcul et règle métier

Le MouvementRepository calcule le stock disponible à partir de l'historique des mouvements, et le VenteService le compare à la quantité demandée pour appliquer la règle « stock disponible supérieur ou égal à la quantité ». 3. Doublons dans un panier

Les quantités d'un même produit sont cumulées avant le contrôle du stock. 4. Trois réponses à voix haute

    Pourquoi coutUnitaire est copié : La valeur coutUnitaire est copiée dans la ligne de vente au moment de l'encaissement afin de figer le coût d'achat historique et de garantir le calcul de la marge même si les futurs approvisionnements évoluent.

    Calcul du stock et annulation d'une vente : Le stock est calculé à partir des mouvements enregistrés (ENTREE + ANNULATION_VENTE - SORTIE), et l'annulation d'une vente passe son statut à ANNULEE tout en créant des mouvements ANNULATION_VENTE qui réintègrent le stock sans supprimer l'historique ni compter la vente dans le chiffre d'affaires ou la marge.

    Où commence la transaction : La transaction commence dans VenteService au début de l'exécution du cas d'usage afin d'encadrer toutes les vérifications et écritures jusqu'au commit final ou au rollback en cas d'erreur.

Exception: Utilisation d'exception métier pour centraliser les violations de règles métier/domaines tout en restant non vérifiée, elle étend RuntimeException. Elle distingue une règle métier violée d’un bug du programme.

L'id est générer en mémoire par le dépôt avec un simple compteur, Puis avec la base de donnée.

d'abord faire la sauvegarde en memoire d'abord ensuite passer au JDBC et aussi pour faciliter les tests sur le service qu'on utilise l'interface qui est une sorte de contrat que toute classe l'implementant doit respecter, ici la sauvegarde memoire et de la base en commun les meme methodes
