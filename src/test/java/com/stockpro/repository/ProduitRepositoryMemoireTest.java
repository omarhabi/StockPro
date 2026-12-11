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

}
