package com.stockpro.repository;

import com.stockpro.model.Produit;

import java.util.List;
import java.util.Optional;

public interface ProduitRepository {
    Produit save(Produit produit);
    Optional<Produit> findById(int id);
    List<Produit> findAll();
    List<Produit> findActifs();
}
