package com.example.demo.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.demo.repository.entity.User;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import com.example.demo.repository.entity.UserToken;

@Repository
public class UsersTokensRepository {
    private final EntityManager em;

    public UsersTokensRepository(EntityManager em) {
        this.em = em;
    }

    public Optional<UserToken> findByToken(String token) {
        return em.createQuery("FROM UserToken ut WHERE ut.token = :token", UserToken.class)
                .setParameter("token", token)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    public Optional<UserToken> findFirstByUserAndExpirationDateAfterOrderByCreatedAtDesc(User user, LocalDateTime now) {
        String jpql = "FROM UserToken ut " +
                      "WHERE ut.user = :user " +
                      "AND ut.expirationDate > :now " +
                      "ORDER BY ut.createdAt DESC";

        return em.createQuery(jpql, UserToken.class)
                .setParameter("user", user)
                .setParameter("now", now)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Transactional
    public void save(UserToken userToken) {
        if (userToken.getId() == null) {
            em.persist(userToken);
        } else {
            em.merge(userToken);
        }
    }

    @Transactional
    public void delete(UserToken userToken) {
        if (em.contains(userToken)) {
            em.remove(userToken);
        } else {
            em.remove(em.merge(userToken));
        }
        em.flush();
    }
}
