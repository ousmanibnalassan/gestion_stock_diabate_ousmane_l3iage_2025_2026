package com.gestionstock.service;

import com.gestionstock.model.Mouvement;

import java.time.LocalDateTime;
import java.util.List;

public interface MouvementService {
    List<Mouvement> findAllMouvements();
    List<Mouvement> findByProduit(int produitId);
    List<Mouvement> findByPeriode(LocalDateTime debut, LocalDateTime fin);
    void addMouvement(Mouvement mouvement);
    long countMouvementsDuJour();
}