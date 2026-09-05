package com.gestionstock.service;

import com.gestionstock.model.Utilisateur;
import com.gestionstock.util.JPAUtil;
import jakarta.persistence.EntityManager;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Optional;

public class UtilisateurServiceImpl implements UtilisateurService {

    @Override
    public List<Utilisateur> findAllUtilisateurs() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT u FROM Utilisateur u ORDER BY u.nom",
                    Utilisateur.class
            ).getResultList();
        }
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Utilisateur> resultats = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.email = :email",
                    Utilisateur.class
            ).setParameter("email", email).getResultList();

            return resultats.isEmpty() ? Optional.empty() : Optional.of(resultats.get(0));
        }
    }

    @Override
    public Optional<Utilisateur> verifierIdentifiants(String email, String motDePasseEnClair) {
        Optional<Utilisateur> utilisateurOptionnel = findByEmail(email);

        if (utilisateurOptionnel.isEmpty()) {
            return Optional.empty(); // email inconnu
        }

        Utilisateur utilisateur = utilisateurOptionnel.get();

        if (!utilisateur.isActif()) {
            return Optional.empty(); // compte désactivé
        }

        boolean motDePasseCorrect = BCrypt.checkpw(motDePasseEnClair, utilisateur.getMotDePasseHash());

        return motDePasseCorrect ? Optional.of(utilisateur) : Optional.empty();
    }

    @Override
    public void addUtilisateur(Utilisateur u, String motDePasseEnClair) {
        String hash = BCrypt.hashpw(motDePasseEnClair, BCrypt.gensalt());
        u.setMotDePasseHash(hash);

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(u);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Erreur lors de la création de l'utilisateur");
        } finally {
            em.close();
        }
    }

    @Override
    public void updateUtilisateur(Utilisateur u) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(u);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Erreur lors de la modification de l'utilisateur");
        } finally {
            em.close();
        }
    }

    @Override
    public void activerOuDesactiver(Long id, boolean actif) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) {
                u.setActif(actif);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException("Erreur lors de la mise à jour du statut de l'utilisateur");
        } finally {
            em.close();
        }
    }
}