package com.stockpro.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.stockpro.model.Produit;
import org.junit.jupiter.api.Test;

import java.util.Optional;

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
}
