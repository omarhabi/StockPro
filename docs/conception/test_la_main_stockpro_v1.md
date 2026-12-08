# Test à la main complet — StockPro V1 (US02 + US03 + US04 + US07)

## 1. État initial : Enregistrement d'un approvisionnement (US02, le 01/11/2026)

- **`Fournisseur` #1 :** `nom = "Grossiste Niamey"`
- **`Approvisionnement` #1 :** `date_approvisionnement = 01/11/2026`, `fournisseur = #1`
- **`LigneApprovisionnement` #1 :** `approvisionnement = #1`, `produit = Twix`, `quantite = 10`, `prix_achat_unitaire = 1200`
- **`LigneApprovisionnement` #2 :** `approvisionnement = #1`, `produit = Autre Produit`, `quantite = 10`, `prix_achat_unitaire = 1000`
- **`MouvementStock` #1 :** `type_mouvement = ENTREE`, `quantite = 10`, `date_mouvement = 01/11/2026`, `produit = Twix`, `ligne_approvisionnement = #1`
- **`MouvementStock` #2 :** `type_mouvement = ENTREE`, `quantite = 10`, `date_mouvement = 01/11/2026`, `produit = Autre Produit`, `ligne_approvisionnement = #2`

### Vérification des stocks après approvisionnement

- **Stock(`Twix`) :** $10 + 0 - 0 = 10$
- **Stock(`Autre Produit`) :** $10 + 0 - 0 = 10$

## 2. Validation d'une vente (US03, le 20/11/2026 : 2 Twix + 3 Autre Produit)

- **`Vente` #1 :** `date_vente = 20/11/2026`, `statut = VALIDEE`
- **`LigneVente` #1 :** `vente = #1`, `produit = Twix`, `quantite = 2`, `prix_unitaire = 2000`, `cout_unitaire = 1200`
- **`LigneVente` #2 :** `vente = #1`, `produit = Autre Produit`, `quantite = 3`, `prix_unitaire = 1500`, `cout_unitaire = 1000`
- **`MouvementStock` #3 :** `type_mouvement = SORTIE`, `quantite = 2`, `date_mouvement = 20/11/2026`, `produit = Twix`, `ligne_vente = #1`
- **`MouvementStock` #4 :** `type_mouvement = SORTIE`, `quantite = 3`, `date_mouvement = 20/11/2026`, `produit = Autre Produit`, `ligne_vente = #2`

### Vérifications après validation de la vente

- **Stock(`Twix`) :** $10 + 0 - 2 = 8$
- **Stock(`Autre Produit`) :** $10 + 0 - 3 = 7$
- **Total / Chiffre d'affaires (calculé, non stocké) :**
  $$\text{Total} = (2 \times 2000) + (3 \times 1500) = 4000 + 4500 = 8500\text{ F}$$
- **Marge brute de la vente (US07 — calculée à partir des prix et coûts figés) :**
  $$\text{Marge} = ((2000 - 1200) \times 2) + ((1500 - 1000) \times 3) = 1600 + 1500 = 3100\text{ F}$$

## 3. Annulation de la vente (US04, le 20/11/2026)

- **`Vente` #1 :** `statut` passe de `VALIDEE` à `ANNULEE`
- **`MouvementStock` #5 :** `type_mouvement = ANNULATION_VENTE`, `quantite = 2`, `date_mouvement = 20/11/2026`, `produit = Twix`, `ligne_vente = #1`
- **`MouvementStock` #6 :** `type_mouvement = ANNULATION_VENTE`, `quantite = 3`, `date_mouvement = 20/11/2026`, `produit = Autre Produit`, `ligne_vente = #2`

### Vérifications après annulation de la vente

- **Stock(`Twix`) :** $10 + 2 - 2 = 10$
- **Stock(`Autre Produit`) :** $10 + 3 - 3 = 10$
- **Impact financier (US07) :** Puisque le statut de `Vente` #1 est désormais `ANNULEE`, cette vente est exclue du calcul du chiffre d'affaires ($\text{CA} = 0\text{ F}$) et de la marge ($\text{Marge} = 0\text{ F}$).
- **Contrôle d'intégrité (`{XOR}` et unicité) :** Chacun des 6 mouvements est lié à un produit et à une seule origine (`ligne_approvisionnement` ou `ligne_vente`), et aucune ligne de vente ne possède deux mouvements du même type.
