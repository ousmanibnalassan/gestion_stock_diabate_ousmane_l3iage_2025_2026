package com.gestionstock.controller;

import com.gestionstock.model.Produit;
import com.gestionstock.service.MouvementService;
import com.gestionstock.service.MouvementServiceImpl;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML
    private Label labelTotalProduits;
    @FXML
    private Label labelStockBas;
    @FXML
    private Label labelValeurStock;
    @FXML
    private Label labelMouvementsJour;
    @FXML
    private ListView<String> listeAlertesStockBas;

    private final ProduitService produitService = new ProduitServiceImpl();
    private final MouvementService mouvementService = new MouvementServiceImpl();

    @FXML
    public void initialize() {
        long totalProduits = produitService.countTotalProduits();
        long stockBas = produitService.countProduitsStockBas();
        double valeurStock = produitService.calculerValeurTotaleStock();
        long mouvementsJour = mouvementService.countMouvementsDuJour();

        labelTotalProduits.setText(String.valueOf(totalProduits));
        labelStockBas.setText(String.valueOf(stockBas));
        labelValeurStock.setText(String.format("%,.0f FCFA", valeurStock));
        labelMouvementsJour.setText(String.valueOf(mouvementsJour));

        List<Produit> produitsEnAlerte = produitService.findByStockBas();
        List<String> lignesAlertes = produitsEnAlerte.stream()
                .map(p -> p.getNom() + " — stock: " + p.getQuantiteStock() + " (min: " + p.getQuantiteMin() + ")")
                .collect(Collectors.toList());

        listeAlertesStockBas.setItems(FXCollections.observableArrayList(lignesAlertes));
    }
}