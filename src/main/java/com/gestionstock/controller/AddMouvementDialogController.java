package com.gestionstock.controller;

import com.gestionstock.model.Mouvement;
import com.gestionstock.model.Produit;
import com.gestionstock.model.enums.TypeMouvement;
import com.gestionstock.service.MouvementService;
import com.gestionstock.service.MouvementServiceImpl;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddMouvementDialogController {

    @FXML
    private ComboBox<Produit> comboProduit;
    @FXML
    private RadioButton radioEntree;
    @FXML
    private RadioButton radioSortie;
    @FXML
    private TextField champQuantite;
    @FXML
    private TextField champMotif;
    @FXML
    private Label labelStockResultant;
    @FXML
    private Label labelErreur;
    @FXML
    private Button boutonAnnuler;

    private final MouvementService mouvementService = new MouvementServiceImpl();
    private final ProduitService produitService = new ProduitServiceImpl();

    private boolean enregistrementReussi = false;

    @FXML
    public void initialize() {
        comboProduit.setItems(FXCollections.observableArrayList(produitService.findAllProduits()));

        comboProduit.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Produit p) {
                return p != null ? p.getNom() + " (stock: " + p.getQuantiteStock() + ")" : "";
            }
            @Override
            public Produit fromString(String s) {
                return null;
            }
        });

        // Recalcule l'aperçu du stock à chaque changement pertinent
        comboProduit.valueProperty().addListener((obs, ancien, nouveau) -> mettreAJourApercu());
        champQuantite.textProperty().addListener((obs, ancien, nouveau) -> mettreAJourApercu());
        radioEntree.selectedProperty().addListener((obs, ancien, nouveau) -> mettreAJourApercu());
        radioSortie.selectedProperty().addListener((obs, ancien, nouveau) -> mettreAJourApercu());
    }

    private void mettreAJourApercu() {
        Produit produit = comboProduit.getValue();
        String quantiteTexte = champQuantite.getText();

        if (produit == null || quantiteTexte == null || quantiteTexte.isBlank()) {
            labelStockResultant.setText("-");
            return;
        }

        try {
            int quantite = Integer.parseInt(quantiteTexte);
            int stockActuel = produit.getQuantiteStock();
            int stockResultant = radioEntree.isSelected() ? stockActuel + quantite : stockActuel - quantite;
            labelStockResultant.setText(String.valueOf(stockResultant));
        } catch (NumberFormatException e) {
            labelStockResultant.setText("-");
        }
    }

    @FXML
    private void enregistrer() {
        labelErreur.setText("");

        Produit produit = comboProduit.getValue();
        String quantiteTexte = champQuantite.getText();
        String motif = champMotif.getText();
        boolean estSortie = radioSortie.isSelected();

        if (produit == null) {
            labelErreur.setText("Veuillez sélectionner un produit.");
            return;
        }

        int quantite;
        try {
            quantite = Integer.parseInt(quantiteTexte);
            if (quantite <= 0) {
                labelErreur.setText("La quantité doit être un entier strictement positif.");
                return;
            }
        } catch (NumberFormatException e) {
            labelErreur.setText("La quantité doit être un nombre entier valide.");
            return;
        }

        if (estSortie && (motif == null || motif.isBlank())) {
            labelErreur.setText("Le motif est obligatoire pour une sortie.");
            return;
        }

        if (estSortie && quantite > produit.getQuantiteStock()) {
            labelErreur.setText("Stock insuffisant : quantité demandée supérieure au stock disponible (" + produit.getQuantiteStock() + ").");
            return;
        }

        TypeMouvement type = estSortie ? TypeMouvement.SORTIE : TypeMouvement.ENTRE;

        Mouvement mouvement = new Mouvement(produit, type, quantite, motif, null);

        try {
            mouvementService.addMouvement(mouvement);
            enregistrementReussi = true;
            fermerFenetre();
        } catch (Exception e) {
            labelErreur.setText(e.getMessage() != null ? e.getMessage() : "Erreur lors de l'enregistrement du mouvement.");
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