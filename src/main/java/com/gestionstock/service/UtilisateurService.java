package com.gestionstock.service;

import com.gestionstock.model.Utilisateur;

import java.util.List;
import java.util.Optional;

public interface UtilisateurService {
    List<Utilisateur> findAllUtilisateurs();
    Optional<Utilisateur> findByEmail(String email);
    Optional<Utilisateur> verifierIdentifiants(String email, String motDePasseEnClair);
    void addUtilisateur(Utilisateur u, String motDePasseEnClair);
    void updateUtilisateur(Utilisateur u);
    void activerOuDesactiver(Long id, boolean actif);
}