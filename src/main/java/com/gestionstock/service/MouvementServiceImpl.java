package com.gestionstock.service;

import com.gestionstock.model.Mouvement;
import com.gestionstock.model.Produit;
import com.gestionstock.model.enums.TypeMouvement;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;

public class MouvementServiceImpl implements MouvementService {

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

            // On recharge le produit dans CETTE transaction (même EntityManager) pour éviter
            // le piège du "detached instance" qu'on a rencontré avec deleteProduit
            Produit produit = em.find(Produit.class, mouvement.getProduit().getId());

            if (produit == null) {
                throw new IllegalArgumentException("Produit introuvable.");
            }

            int quantite = mouvement.getQuantite();

            if (mouvement.getType() == TypeMouvement.ENTRE) {
                produit.setQuantiteStock(produit.getQuantiteStock() + quantite);
            } else { // SORTIE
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
            em.merge(produit); // sauvegarde le nouveau stock du produit

            em.getTransaction().commit(); // le mouvement ET le stock sont sauvegardés ensemble

        } catch (Exception e) {
            em.getTransaction().rollback(); // si erreur, on annule tout : ni mouvement ni changement de stock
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
}