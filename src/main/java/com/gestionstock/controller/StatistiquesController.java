package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Fournisseur;
import com.gestionstock.service.*;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class StatistiquesController {

    @FXML
    private DatePicker datePickerDebut;
    @FXML
    private DatePicker datePickerFin;
    @FXML
    private Label labelValeurStock;
    @FXML
    private Label labelProduitPlusMouvemente;
    @FXML
    private Label labelCategoriePlusForteValeur;
    @FXML
    private Label labelFournisseurPlusDeProduits;
    @FXML
    private BarChart<String, Number> graphiqueBarres;
    @FXML
    private PieChart graphiqueCamembert;

    private final ProduitService produitService = new ProduitServiceImpl();
    private final CategorieService categorieService = new CategorieServiceImpl();
    private final FournisseurService fournisseurService = new FournisseurServiceImpl();
    private final MouvementService mouvementService = new MouvementServiceImpl();

    @FXML
    public void initialize() {
        // Par défaut : les 6 derniers mois
        datePickerDebut.setValue(LocalDate.now().minusMonths(6));
        datePickerFin.setValue(LocalDate.now());

        chargerStatistiques();
    }

    @FXML
    private void appliquerFiltre() {
        chargerStatistiques();
    }

    private void chargerStatistiques() {
        LocalDate dateDebut = datePickerDebut.getValue();
        LocalDate dateFin = datePickerFin.getValue();

        if (dateDebut == null || dateFin == null) {
            return;
        }

        LocalDateTime debut = dateDebut.atStartOfDay();
        LocalDateTime fin = dateFin.atTime(23, 59, 59);

        // Cartes de chiffres
        double valeurStock = produitService.calculerValeurTotaleStock();
        labelValeurStock.setText(String.format("%,.0f FCFA", valeurStock));

        String produitPlusMouvemente = mouvementService.findProduitLePlusMouvemente(debut, fin);
        labelProduitPlusMouvemente.setText(produitPlusMouvemente);

        labelCategoriePlusForteValeur.setText(trouverCategoriePlusForteValeur());
        labelFournisseurPlusDeProduits.setText(trouverFournisseurPlusDeProduits());

        // Graphiques
        construireGraphiqueBarres(debut, fin);
        construireGraphiqueCamembert();
    }

    private String trouverCategoriePlusForteValeur() {
        List<Categorie> categories = categorieService.findAllCategories();

        String meilleureCategorie = "Aucune";
        double meilleureValeur = -1;

        for (Categorie c : categories) {
            double valeur = categorieService.calculerValeurStockParCategorie(c.getId());
            if (valeur > meilleureValeur) {
                meilleureValeur = valeur;
                meilleureCategorie = c.getNom();
            }
        }
        return meilleureCategorie;
    }

    private String trouverFournisseurPlusDeProduits() {
        List<Fournisseur> fournisseurs = fournisseurService.findAllFournisseurs();

        String meilleurFournisseur = "Aucun";
        long meilleurNombre = -1;

        for (Fournisseur f : fournisseurs) {
            long nombre = fournisseurService.countProduitsByFournisseur(f.getId());
            if (nombre > meilleurNombre) {
                meilleurNombre = nombre;
                meilleurFournisseur = f.getNom();
            }
        }
        return meilleurFournisseur;
    }

    private void construireGraphiqueBarres(LocalDateTime debut, LocalDateTime fin) {
        graphiqueBarres.getData().clear();

        Map<String, Integer> entreesParMois = mouvementService.calculerEntreesParMois(debut, fin);
        Map<String, Integer> sortiesParMois = mouvementService.calculerSortiesParMois(debut, fin);

        XYChart.Series<String, Number> serieEntrees = new XYChart.Series<>();
        serieEntrees.setName("Entrées");
        for (Map.Entry<String, Integer> entry : entreesParMois.entrySet()) {
            serieEntrees.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        XYChart.Series<String, Number> serieSorties = new XYChart.Series<>();
        serieSorties.setName("Sorties");
        for (Map.Entry<String, Integer> entry : sortiesParMois.entrySet()) {
            serieSorties.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        graphiqueBarres.getData().add(serieEntrees);
        graphiqueBarres.getData().add(serieSorties);
    }

    private void construireGraphiqueCamembert() {
        graphiqueCamembert.getData().clear();

        List<Categorie> categories = categorieService.findAllCategories();

        for (Categorie c : categories) {
            double valeur = categorieService.calculerValeurStockParCategorie(c.getId());
            if (valeur > 0) {
                graphiqueCamembert.getData().add(new PieChart.Data(c.getNom(), valeur));
            }
        }
    }
}