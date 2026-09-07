package com.gestionstock.service;

import com.gestionstock.model.Mouvement;
import com.gestionstock.model.Produit;
import com.gestionstock.model.enums.TypeMouvement;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MouvementServiceImpl implements MouvementService {

    private static final DateTimeFormatter FORMAT_MOIS = DateTimeFormatter.ofPattern("MM/yyyy");

    @Override
    public List<Mouvement> findAllMouvements() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT m FROM Mouvement m " +
                            "LEFT JOIN FETCH m.produit " +
                            "ORDER BY m.dateMouvement DESC",
                    Mouvement.class
            ).getResultList();
        }
    }

    @Override
    public List<Mouvement> findByProduit(int produitId) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT m FROM Mouvement m " +
                            "WHERE m.produit.id = :produitId " +
                            "ORDER BY m.dateMouvement DESC",
                    Mouvement.class
            ).setParameter("produitId", produitId).getResultList();
        }
    }

    @Override
    public List<Mouvement> findByPeriode(LocalDateTime debut, LocalDateTime fin) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT m FROM Mouvement m " +
                            "LEFT JOIN FETCH m.produit " +
                            "WHERE m.dateMouvement BETWEEN :debut AND :fin " +
                            "ORDER BY m.dateMouvement DESC",
                    Mouvement.class
            ).setParameter("debut", debut).setParameter("fin", fin).getResultList();
        }
    }

    @Override
    public void addMouvement(Mouvement mouvement) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Produit produit = em.find(Produit.class, mouvement.getProduit().getId());

            if (produit == null) {
                throw new IllegalArgumentException("Produit introuvable.");
            }

            int quantite = mouvement.getQuantite();

            if (mouvement.getType() == TypeMouvement.ENTRE) {
                produit.setQuantiteStock(produit.getQuantiteStock() + quantite);
            } else {
                if (quantite > produit.getQuantiteStock()) {
                    throw new IllegalStateException("Stock insuffisant : quantité demandée supérieure au stock disponible.");
                }
                produit.setQuantiteStock(produit.getQuantiteStock() - quantite);
            }

            mouvement.setProduit(produit);
            if (mouvement.getDateMouvement() == null) {
                mouvement.setDateMouvement(LocalDateTime.now());
            }

            em.persist(mouvement);
            em.merge(produit);

            em.getTransaction().commit();

        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException(e.getMessage() != null ? e.getMessage() : "Erreur lors de l'enregistrement du mouvement");
        } finally {
            em.close();
        }
    }

    @Override
    public long countMouvementsDuJour() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            LocalDateTime debutJournee = LocalDateTime.now().toLocalDate().atStartOfDay();
            LocalDateTime finJournee = debutJournee.plusDays(1);

            return em.createQuery(
                    "SELECT COUNT(m) FROM Mouvement m WHERE m.dateMouvement >= :debut AND m.dateMouvement < :fin",
                    Long.class
            ).setParameter("debut", debutJournee).setParameter("fin", finJournee).getSingleResult();
        }
    }

    @Override
    public String findProduitLePlusMouvemente(LocalDateTime debut, LocalDateTime fin) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Object[]> resultats = em.createQuery(
                    "SELECT p.nom, SUM(m.quantite) as total FROM Mouvement m " +
                            "JOIN m.produit p " +
                            "WHERE m.dateMouvement BETWEEN :debut AND :fin " +
                            "GROUP BY p.nom " +
                            "ORDER BY total DESC",
                    Object[].class
            ).setParameter("debut", debut).setParameter("fin", fin).setMaxResults(1).getResultList();

            return resultats.isEmpty() ? "Aucun" : (String) resultats.get(0)[0];
        }
    }

    @Override
    public Map<String, Integer> calculerEntreesParMois(LocalDateTime debut, LocalDateTime fin) {
        return calculerQuantitesParMois(debut, fin, TypeMouvement.ENTRE);
    }

    @Override
    public Map<String, Integer> calculerSortiesParMois(LocalDateTime debut, LocalDateTime fin) {
        return calculerQuantitesParMois(debut, fin, TypeMouvement.SORTIE);
    }

    private Map<String, Integer> calculerQuantitesParMois(LocalDateTime debut, LocalDateTime fin, TypeMouvement type) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Mouvement> mouvements = em.createQuery(
                    "SELECT m FROM Mouvement m " +
                            "WHERE m.type = :type AND m.dateMouvement BETWEEN :debut AND :fin",
                    Mouvement.class
            ).setParameter("type", type).setParameter("debut", debut).setParameter("fin", fin).getResultList();

            Map<String, Integer> resultat = new LinkedHashMap<>();
            for (Mouvement m : mouvements) {
                String cle = m.getDateMouvement().format(FORMAT_MOIS);
                resultat.merge(cle, m.getQuantite(), Integer::sum);
            }
            return resultat;
        }
    }
}