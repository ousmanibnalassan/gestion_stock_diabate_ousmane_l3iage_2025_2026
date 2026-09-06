package com.gestionstock.controller;

import com.gestionstock.model.Mouvement;
import com.gestionstock.service.MouvementService;
import com.gestionstock.service.MouvementServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MouvementController {

    @FXML
    private TableView<Mouvement> tableMouvements;
    @FXML
    private TableColumn<Mouvement, String> colonneDate;
    @FXML
    private TableColumn<Mouvement, String> colonneProduit;
    @FXML
    private TableColumn<Mouvement, String> colonneType;
    @FXML
    private TableColumn<Mouvement, Integer> colonneQuantite;
    @FXML
    private TableColumn<Mouvement, String> colonneMotif;

    private final MouvementService mouvementService = new MouvementServiceImpl();

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colonneDate.setCellValueFactory(data -> {
            var date = data.getValue().getDateMouvement();
            return new javafx.beans.property.SimpleStringProperty(date != null ? date.format(FORMAT_DATE) : "");
        });
        colonneProduit.setCellValueFactory(data -> {
            var produit = data.getValue().getProduit();
            return new javafx.beans.property.SimpleStringProperty(produit != null ? produit.getNom() : "");
        });
        colonneType.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getType().toString())
        );
        colonneQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colonneMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
    }

    private void chargerDonnees() {
        List<Mouvement> mouvements = mouvementService.findAllMouvements();
        ObservableList<Mouvement> liste = FXCollections.observableArrayList(mouvements);
        tableMouvements.setItems(liste);
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/AddMouvementDialog.fxml"));
            Parent racine = loader.load();

            Stage fenetreDialogue = new Stage();
            fenetreDialogue.setTitle("Nouveau Mouvement");
            fenetreDialogue.initModality(Modality.APPLICATION_MODAL);
            fenetreDialogue.setScene(new Scene(racine));
            fenetreDialogue.showAndWait();

            AddMouvementDialogController controller = loader.getController();
            if (controller.isEnregistrementReussi()) {
                chargerDonnees();
            }

        } catch (IOException e) {
            Alert alerteErreur = new Alert(Alert.AlertType.ERROR);
            alerteErreur.setTitle("Erreur");
            alerteErreur.setHeaderText(null);
            alerteErreur.setContentText("Impossible d'ouvrir le formulaire de mouvement.");
            alerteErreur.showAndWait();
        }
    }
}