package com.stockpro.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.stockpro.exception.ExceptionMetier;
import org.junit.jupiter.api.Test;

public class ProduitTest {

    private static final String MSG_NOM_VIDE = "Le nom du produit ne peut pas être vide.";
    private static final String MSG_PRIX_INVALIDE = "Le prix doit être supérieur à 0.";
    private static final String MSG_SEUIL_NEGATIF = "Le seuil ne peut pas être négatif.";

    @Test
    void casNominalCreation() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);

        assertEquals("Chocolat Twix", produit.getNom());
        assertEquals(2000, produit.getPrixVente());
        assertEquals(8, produit.getSeuilAlerte());
        assertTrue(produit.isActif());
    }

    @Test
    void seuilZeroAutorise() {
        Produit produit = assertDoesNotThrow(
                () -> new Produit("Eau minérale", 500, 0)
        );

        assertEquals(0, produit.getSeuilAlerte());
        assertTrue(produit.isActif());
    }

    @Test
    void prixEgalAZeroException() {
        ExceptionMetier exception = assertThrows(
                ExceptionMetier.class,
                () -> new Produit("Clavier", 0, 5)
        );
        assertEquals(MSG_PRIX_INVALIDE, exception.getMessage());
    }

    @Test
    void prixNegatifException() {
        ExceptionMetier exception = assertThrows(
                ExceptionMetier.class,
                () -> new Produit("Souris", -100, 5)
        );
        assertEquals(MSG_PRIX_INVALIDE, exception.getMessage());
    }

    @Test
    void seuilNegatifException() {
        ExceptionMetier exception = assertThrows(
                ExceptionMetier.class,
                () -> new Produit("Clavier", 1000, -1)
        );
        assertEquals(MSG_SEUIL_NEGATIF, exception.getMessage());
    }

    @Test
    void nomVideOuNullException() {
        ExceptionMetier exBlanc = assertThrows(
                ExceptionMetier.class,
                () -> new Produit(" ", 1000, 5)
        );
        assertEquals(MSG_NOM_VIDE, exBlanc.getMessage());

        ExceptionMetier exNull = assertThrows(
                ExceptionMetier.class,
                () -> new Produit(null, 1000, 5)
        );
        assertEquals(MSG_NOM_VIDE, exNull.getMessage());
    }

    @Test
    void desactivationProduit() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);

        assertTrue(produit.isActif());
        produit.desactiver();

        assertFalse(produit.isActif());
    }

    @Test
    void reactivationProduit() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);
        produit.desactiver();
        assertFalse(produit.isActif());

        produit.activer();
        assertTrue(produit.isActif());
    }

    @Test
    void succesModificationAttributProduit() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);
        produit.setNom("Biscuit Oreo");
        produit.setPrixVente(1500);
        produit.setSeuilAlerte(5);

        assertEquals("Biscuit Oreo", produit.getNom());
        assertEquals(1500, produit.getPrixVente());
        assertEquals(5, produit.getSeuilAlerte());
    }

    @Test
    void refusModificationNomVide() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);

        ExceptionMetier exVide = assertThrows(ExceptionMetier.class, () -> produit.setNom(""));
        assertEquals(MSG_NOM_VIDE, exVide.getMessage());

        ExceptionMetier exBlanc = assertThrows(ExceptionMetier.class, () -> produit.setNom("   "));
        assertEquals(MSG_NOM_VIDE, exBlanc.getMessage());

        ExceptionMetier exNull = assertThrows(ExceptionMetier.class, () -> produit.setNom(null));
        assertEquals(MSG_NOM_VIDE, exNull.getMessage());
    }

    @Test
    void refusModificationPrixInvalide() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);

        ExceptionMetier exZero = assertThrows(ExceptionMetier.class, () -> produit.setPrixVente(0));
        assertEquals(MSG_PRIX_INVALIDE, exZero.getMessage());

        ExceptionMetier exNegatif = assertThrows(ExceptionMetier.class, () -> produit.setPrixVente(-500));
        assertEquals(MSG_PRIX_INVALIDE, exNegatif.getMessage());
    }

    @Test
    void refusModificationSeuilNegatif() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);

        ExceptionMetier exception = assertThrows(ExceptionMetier.class, () -> produit.setSeuilAlerte(-1));
        assertEquals(MSG_SEUIL_NEGATIF, exception.getMessage());
    }

    @Test
    void idInvalideProduitNeuf() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);
        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> produit.setId(0)
        );
        assertEquals("L'identifiant du produit doit être supérieur à zéro.", exception.getMessage());

        Exception exception1 = assertThrows( IllegalArgumentException.class, () -> produit.setId(-3) );
        assertEquals("L'identifiant du produit doit être supérieur à zéro.", exception1.getMessage());
    }

    @Test
    void produitNeufIdZero() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);

        assertEquals(0, produit.getId());
    }

    @Test
    void verificationIdAttribuer() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);
        produit.setId(1);
        assertEquals(1, produit.getId());
    }

    @Test
    void modificationIdPlusUneFois() {
        Produit produit = new Produit("Chocolat Twix", 2000, 8);
        produit.setId(1);
        Exception exception = assertThrows( IllegalStateException.class, () -> produit.setId(5) );
        assertEquals("L'identifiant a déjà été attribué.", exception.getMessage());
    }
}