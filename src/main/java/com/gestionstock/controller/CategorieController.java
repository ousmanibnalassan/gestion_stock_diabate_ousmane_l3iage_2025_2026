package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.service.CategorieService;
import com.gestionstock.service.CategorieServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class CategorieController {

    @FXML
    private TableView<Categorie> tableCategories;
    @FXML
    private TableColumn<Categorie, String> colonneNom;
    @FXML
    private TableColumn<Categorie, String> colonneDescription;
    @FXML
    private TableColumn<Categorie, Long> colonneNbProduits;

    private final CategorieService categorieService = new CategorieServiceImpl();

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colonneNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colonneDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colonneNbProduits.setCellValueFactory(data -> {
            long nb = categorieService.countProduitsByCategorie(data.getValue().getId());
            return new javafx.beans.property.SimpleObjectProperty<>(nb);
        });
    }

    private void chargerDonnees() {
        List<Categorie> categories = categorieService.findAllCategories();
        ObservableList<Categorie> liste = FXCollections.observableArrayList(categories);
        tableCategories.setItems(liste);
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    @FXML
    private void ouvrirFormulaireModification() {
        Categorie categorieSelectionnee = tableCategories.getSelectionModel().getSelectedItem();

        if (categorieSelectionnee == null) {
            afficherAlerteInfo("Veuillez sélectionner une catégorie à modifier.");
            return;
        }

        ouvrirFormulaire(categorieSelectionnee);
    }

    private void ouvrirFormulaire(Categorie categorieAModifier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/AddCategorieDialog.fxml"));
            Parent racine = loader.load();

            AddCategorieDialogController controller = loader.getController();
            if (categorieAModifier != null) {
                controller.preRemplirPourModification(categorieAModifier);
            }

            Stage fenetreDialogue = new Stage();
            fenetreDialogue.setTitle(categorieAModifier != null ? "Modifier Categorie" : "Nouvelle Categorie");
            fenetreDialogue.initModality(Modality.APPLICATION_MODAL);
            fenetreDialogue.setScene(new Scene(racine));
            fenetreDialogue.showAndWait();

            if (controller.isEnregistrementReussi()) {
                chargerDonnees();
            }

        } catch (IOException e) {
            afficherAlerteErreur("Impossible d'ouvrir le formulaire de catégorie.");
        }
    }

    @FXML
    private void supprimerCategorie() {
        Categorie categorieSelectionnee = tableCategories.getSelectionModel().getSelectedItem();

        if (categorieSelectionnee == null) {
            afficherAlerteInfo("Veuillez sélectionner une catégorie à supprimer.");
            return;
        }

        long nbProduitsRattaches = categorieService.countProduitsByCategorie(categorieSelectionnee.getId());
        if (nbProduitsRattaches > 0) {
            afficherAlerteErreur("Impossible de supprimer cette catégorie : " + nbProduitsRattaches + " produit(s) y sont encore rattachés.");
            return;
        }

        Alert alerteConfirmation = new Alert(Alert.AlertType.CONFIRMATION);
        alerteConfirmation.setTitle("Confirmation de suppression");
        alerteConfirmation.setHeaderText(null);
        alerteConfirmation.setContentText("Voulez-vous vraiment supprimer la catégorie \"" + categorieSelectionnee.getNom() + "\" ?");

        Optional<ButtonType> reponse = alerteConfirmation.showAndWait();

        if (reponse.isPresent() && reponse.get() == ButtonType.OK) {
            categorieService.deleteCategorie(categorieSelectionnee.getId());
            chargerDonnees();
        }
    }

    private void afficherAlerteInfo(String message) {
        Alert alerte = new Alert(Alert.AlertType.INFORMATION);
        alerte.setTitle("Information");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }

    private void afficherAlerteErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}