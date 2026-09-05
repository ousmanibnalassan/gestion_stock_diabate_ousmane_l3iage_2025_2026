package com.gestionstock.util;

import com.gestionstock.model.Utilisateur;

public class Session {

    private static Utilisateur utilisateurConnecte;

    private Session() {
        // Empêche d'instancier cette classe, elle ne contient que des méthodes statiques
    }

    public static void connecter(Utilisateur utilisateur) {
        utilisateurConnecte = utilisateur;
    }

    public static void deconnecter() {
        utilisateurConnecte = null;
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public static boolean estAdmin() {
        return estConnecte() && utilisateurConnecte.getRole() == com.gestionstock.model.enums.RoleUtilisateur.ADMIN;
    }
}