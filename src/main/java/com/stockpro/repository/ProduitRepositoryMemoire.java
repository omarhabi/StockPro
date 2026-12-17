package com.stockpro.repository;

import com.stockpro.model.Produit;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProduitRepositoryMemoire implements ProduitRepository {
    private final Map<Integer, Produit> produits = new HashMap<>();
    private int prochainId = 1;

    @Override
    public Produit save(Produit produit) {
        if (produit.getId() == 0) {
            int idAttribue = prochainId++;
            produit.setId(idAttribue);
            produits.put(idAttribue, produit);
        } else {
            if (!produits.containsKey(produit.getId())) {
                throw new IllegalArgumentException("Produit inconnu de ce dépôt.");
            }
            produits.put(produit.getId(), produit);
        }
        return produit;
    }

    @Override
    public Optional<Produit> findById(int id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public List<Produit> findAll() {
        return List.of();
    }

    @Override
    public List<Produit> findActifs() {
        return List.of();
    }
}
