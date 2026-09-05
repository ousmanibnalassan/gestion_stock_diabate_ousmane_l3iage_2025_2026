package com.gestionstock.controller;

import com.gestionstock.model.Utilisateur;
import com.gestionstock.service.UtilisateurService;
import com.gestionstock.service.UtilisateurServiceImpl;
import com.gestionstock.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML
    private TextField champEmail;
    @FXML
    private PasswordField champMotDePasse;
    @FXML
    private Label labelErreur;

    private final UtilisateurService utilisateurService = new UtilisateurServiceImpl();

    @FXML
    private void seConnecter() {
        labelErreur.setText("");

        String email = champEmail.getText();
        String motDePasse = champMotDePasse.getText();

        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            labelErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        Optional<Utilisateur> utilisateurOptionnel = utilisateurService.verifierIdentifiants(email.trim(), motDePasse);

        if (utilisateurOptionnel.isEmpty()) {
            labelErreur.setText("Email ou mot de passe incorrect, ou compte désactivé.");
            return;
        }

        // Connexion réussie : on enregistre l'utilisateur dans la session
        Session.connecter(utilisateurOptionnel.get());

        ouvrirMenuPrincipal();
    }

    private void ouvrirMenuPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/main.fxml"));
            Parent racine = loader.load();

            Stage stageActuel = (Stage) champEmail.getScene().getWindow();
            stageActuel.setScene(new Scene(racine));
            stageActuel.setTitle("Gestion de Stock");
            stageActuel.centerOnScreen();

        } catch (IOException e) {
            labelErreur.setText("Erreur lors du chargement de l'application.");
        }
    }
}