package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Fournisseur;
import com.gestionstock.model.Produit;
import com.gestionstock.service.CategorieService;
import com.gestionstock.service.CategorieServiceImpl;
import com.gestionstock.service.FournisseurService;
import com.gestionstock.service.FournisseurServiceImpl;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddProduitDialogController {

    @FXML
    private TextField champNom;
    @FXML
    private ComboBox<Categorie> comboCategorie;
    @FXML
    private ComboBox<Fournisseur> comboFournisseur;
    @FXML
    private TextField champPrix;
    @FXML
    private TextField champPrixPromo;
    @FXML
    private TextField champQuantiteStock;
    @FXML
    private TextField champQuantiteMin;
    @FXML
    private Label labelErreur;
    @FXML
    private Button boutonEnregistrer;
    @FXML
    private Button boutonAnnuler;

    private final ProduitService produitService = new ProduitServiceImpl();
    private final CategorieService categorieService = new CategorieServiceImpl();
    private final FournisseurService fournisseurService = new FournisseurServiceImpl();

    // Permet au ProduitController d'être averti si un produit a bien été enregistré
    private boolean produitEnregistre = false;

    @FXML
    public void initialize() {
        // Remplir les ComboBox avec les données de la base
        comboCategorie.setItems(FXCollections.observableArrayList(categorieService.findAllCategories()));
        comboFournisseur.setItems(FXCollections.observableArrayList(fournisseurService.findAllFournisseurs()));

        // Afficher le nom plutôt que l'objet complet dans les ComboBox
        comboCategorie.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Categorie c) {
                return c != null ? c.getNom() : "";
            }
            @Override
            public Categorie fromString(String s) {
                return null;
            }
        });

        comboFournisseur.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Fournisseur f) {
                return f != null ? f.getNom() : "";
            }
            @Override
            public Fournisseur fromString(String s) {
                return null;
            }
        });
    }

    @FXML
    private void enregistrer() {
        labelErreur.setText("");

        String nom = champNom.getText();
        String prixTexte = champPrix.getText();
        String prixPromoTexte = champPrixPromo.getText();
        String stockTexte = champQuantiteStock.getText();
        String stockMinTexte = champQuantiteMin.getText();

        // Validation : nom
        if (nom == null || nom.trim().length() < 2) {
            labelErreur.setText("Le nom doit contenir au moins 2 caractères.");
            return;
        }

        // Validation : prix
        double prix;
        try {
            prix = Double.parseDouble(prixTexte);
            if (prix <= 0) {
                labelErreur.setText("Le prix doit être strictement positif.");
                return;
            }
        } catch (NumberFormatException e) {
            labelErreur.setText("Le prix doit être un nombre valide.");
            return;
        }

        // Validation : prix promo (optionnel)
        double prixPromo = 0;
        if (prixPromoTexte != null && !prixPromoTexte.isBlank()) {
            try {
                prixPromo = Double.parseDouble(prixPromoTexte);
                if (prixPromo <= 0 || prixPromo >= prix) {
                    labelErreur.setText("Le prix promo doit être positif et inférieur au prix normal.");
                    return;
                }
            } catch (NumberFormatException e) {
                labelErreur.setText("Le prix promo doit être un nombre valide.");
                return;
            }
        }

        // Validation : quantité en stock
        int quantiteStock;
        try {
            quantiteStock = Integer.parseInt(stockTexte);
            if (quantiteStock < 0) {
                labelErreur.setText("La quantité en stock doit être positive ou nulle.");
                return;
            }
        } catch (NumberFormatException e) {
            labelErreur.setText("La quantité en stock doit être un nombre entier valide.");
            return;
        }

        // Validation : quantité minimum
        int quantiteMin;
        try {
            quantiteMin = Integer.parseInt(stockMinTexte);
            if (quantiteMin < 0) {
                labelErreur.setText("La quantité minimum doit être positive ou nulle.");
                return;
            }
        } catch (NumberFormatException e) {
            labelErreur.setText("La quantité minimum doit être un nombre entier valide.");
            return;
        }

        // Validation : catégorie et fournisseur sélectionnés
        Categorie categorieSelectionnee = comboCategorie.getValue();
        Fournisseur fournisseurSelectionne = comboFournisseur.getValue();

        if (categorieSelectionnee == null) {
            labelErreur.setText("Veuillez sélectionner une catégorie.");
            return;
        }
        if (fournisseurSelectionne == null) {
            labelErreur.setText("Veuillez sélectionner un fournisseur.");
            return;
        }

        // Construction et sauvegarde du produit
        Produit produit = new Produit(nom.trim(), quantiteStock, quantiteMin, prix, categorieSelectionnee, fournisseurSelectionne);
        produit.setPrixPromo(prixPromo);

        try {
            produitService.addProduit(produit);
            produitEnregistre = true;
            fermerFenetre();
        } catch (Exception e) {
            labelErreur.setText("Erreur lors de l'enregistrement du produit.");
        }
    }

    @FXML
    private void annuler() {
        produitEnregistre = false;
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) boutonAnnuler.getScene().getWindow();
        stage.close();
    }

    public boolean isProduitEnregistre() {
        return produitEnregistre;
    }
}