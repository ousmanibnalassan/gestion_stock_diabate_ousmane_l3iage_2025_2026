package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.service.CategorieService;
import com.gestionstock.service.CategorieServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddCategorieDialogController {

    @FXML
    private Label labelTitre;
    @FXML
    private TextField champNom;
    @FXML
    private TextArea champDescription;
    @FXML
    private Label labelErreur;
    @FXML
    private Button boutonAnnuler;

    private final CategorieService categorieService = new CategorieServiceImpl();

    // Si non-null, on est en mode "modification" plutôt que "ajout"
    private Categorie categorieAModifier;

    private boolean enregistrementReussi = false;

    // Appelée par CategorieController avant d'afficher la fenêtre, si on modifie une catégorie existante
    public void preRemplirPourModification(Categorie categorie) {
        this.categorieAModifier = categorie;
        labelTitre.setText("Modifier la Categorie");
        champNom.setText(categorie.getNom());
        champDescription.setText(categorie.getDescription());
    }

    @FXML
    private void enregistrer() {
        labelErreur.setText("");

        String nom = champNom.getText();
        String description = champDescription.getText();

        if (nom == null || nom.trim().length() < 2) {
            labelErreur.setText("Le nom doit contenir au moins 2 caractères.");
            return;
        }

        try {
            if (categorieAModifier != null) {
                // Mode modification
                categorieAModifier.setNom(nom.trim());
                categorieAModifier.setDescription(description);
                categorieService.updateCategorie(categorieAModifier);
            } else {
                // Mode ajout
                Categorie nouvelleCategorie = new Categorie(description, nom.trim());
                categorieService.addCategorie(nouvelleCategorie);
            }
            enregistrementReussi = true;
            fermerFenetre();
        } catch (Exception e) {
            labelErreur.setText("Erreur lors de l'enregistrement de la categorie.");
        }
    }

    @FXML
    private void annuler() {
        enregistrementReussi = false;
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) boutonAnnuler.getScene().getWindow();
        stage.close();
    }

    public boolean isEnregistrementReussi() {
        return enregistrementReussi;
    }
}