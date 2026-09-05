package com.gestionstock.controller;

import com.gestionstock.model.Fournisseur;
import com.gestionstock.service.FournisseurService;
import com.gestionstock.service.FournisseurServiceImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddFournisseurDialogController {

    @FXML
    private Label labelTitre;
    @FXML
    private TextField champNom;
    @FXML
    private TextField champEmail;
    @FXML
    private TextField champTel;
    @FXML
    private Label labelErreur;
    @FXML
    private Button boutonAnnuler;

    private final FournisseurService fournisseurService = new FournisseurServiceImpl();

    private Fournisseur fournisseurAModifier;
    private boolean enregistrementReussi = false;

    public void preRemplirPourModification(Fournisseur fournisseur) {
        this.fournisseurAModifier = fournisseur;
        labelTitre.setText("Modifier le Fournisseur");
        champNom.setText(fournisseur.getNom());
        champEmail.setText(fournisseur.getEmail());
        champTel.setText(fournisseur.getTel());
    }

    @FXML
    private void enregistrer() {
        labelErreur.setText("");

        String nom = champNom.getText();
        String email = champEmail.getText();
        String tel = champTel.getText();

        // Validation : nom
        if (nom == null || nom.trim().length() < 2) {
            labelErreur.setText("Le nom doit contenir au moins 2 caractères.");
            return;
        }

        // Validation : email (format valide si renseigné)
        if (email != null && !email.isBlank()) {
            if (!email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
                labelErreur.setText("Le format de l'email n'est pas valide.");
                return;
            }
        }

        // Validation : téléphone (9 chiffres, débutant par 77, 78, 75, 76 ou 70)
        String telNettoye = tel != null ? tel.replaceAll("\\s+", "") : "";
        if (!telNettoye.isEmpty()) {
            if (!telNettoye.matches("^(77|78|75|76|70)\\d{7}$")) {
                labelErreur.setText("Le téléphone doit contenir 9 chiffres et débuter par 77, 78, 75, 76 ou 70.");
                return;
            }
            tel = telNettoye; // on sauvegarde la version sans espaces
        }

        try {
            if (fournisseurAModifier != null) {
                fournisseurAModifier.setNom(nom.trim());
                fournisseurAModifier.setEmail(email);
                fournisseurAModifier.setTel(tel);
                fournisseurService.updateFournisseur(fournisseurAModifier);
            } else {
                Fournisseur nouveauFournisseur = new Fournisseur(nom.trim(), email, tel);
                fournisseurService.addFournisseur(nouveauFournisseur);
            }
            enregistrementReussi = true;
            fermerFenetre();
        } catch (Exception e) {
            labelErreur.setText("Erreur lors de l'enregistrement du fournisseur.");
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