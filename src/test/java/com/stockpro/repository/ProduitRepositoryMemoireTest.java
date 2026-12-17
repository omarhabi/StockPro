package com.stockpro.repository;

import com.stockpro.model.Produit;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ProduitRepositoryMemoireTest {

    @Test
    void saveProduitNeufIdfindById() {
        ProduitRepository repository = new ProduitRepositoryMemoire();
        Produit produit = new Produit("Chocolat Twix", 2000, 8);
        Produit enregistre = repository.save(produit);
        Optional<Produit> retrouve = repository.findById(1);

        assertEquals(1, enregistre.getId());
        assertTrue(retrouve.isPresent());
        assertEquals(1, retrouve.get().getId());
        assertEquals("Chocolat Twix", retrouve.get().getNom());
    }

    @Test
    void deuxProduitsNeufsRecoiventLesIdsUnEtDeux() {
        ProduitRepository repository = new ProduitRepositoryMemoire();
        Produit premier = new Produit("Eau minérale", 500, 5);
        Produit deuxieme = new Produit("Chocolat Twix", 2000, 8);
        repository.save(premier);
        repository.save(deuxieme);

        assertEquals(1, premier.getId());
        assertEquals(2, deuxieme.getId());
    }

    @Test
    void findByIdInconnuRenvoieOptionalVide() {
        ProduitRepository repository = new ProduitRepositoryMemoire();
        Optional<Produit> retrouve = repository.findById(99);

        assertTrue(retrouve.isEmpty());
    }

    @Test
    void saveProduitDejaEnregistreMetAJourEntreeExistante() {
        ProduitRepository repository = new ProduitRepositoryMemoire();
        Produit produitA = new Produit("Chocolat Twix", 2000, 8);
        repository.save(produitA);

        Produit produitB = new Produit("Chocolat Twix", 2500, 8);
        // produit 1 modifié, tel que le renverrait une base
        produitB.setId(1);
        Produit misAJour = repository.save(produitB);

        Optional<Produit> retrouve = repository.findById(1);
        assertEquals(1, misAJour.getId());
        assertTrue(retrouve.isPresent());
        assertEquals(2500, retrouve.get().getPrixVente());
        assertTrue(repository.findById(2).isEmpty());
    }

    @Test
    void saveProduitAvecIdInconnu() {
        ProduitRepository repository = new ProduitRepositoryMemoire();
        Produit produit = new Produit("Chocolat Twix", 2000, 8);
        produit.setId(99);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> repository.save(produit));
        assertEquals("Produit inconnu de ce dépôt.", exception.getMessage());
        assertTrue(repository.findById(99).isEmpty());
    }
}
