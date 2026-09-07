package com.gestionstock.service;

import com.gestionstock.model.Mouvement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface MouvementService {
    List<Mouvement> findAllMouvements();
    List<Mouvement> findByProduit(int produitId);
    List<Mouvement> findByPeriode(LocalDateTime debut, LocalDateTime fin);
    void addMouvement(Mouvement mouvement);
    long countMouvementsDuJour();
    String findProduitLePlusMouvemente(LocalDateTime debut, LocalDateTime fin);
    Map<String, Integer> calculerEntreesParMois(LocalDateTime debut, LocalDateTime fin);
    Map<String, Integer> calculerSortiesParMois(LocalDateTime debut, LocalDateTime fin);
}