package com.example.demo.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.demo.repository.entity.Ticket;


import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@Repository
public class TicketRepository {

    private final EntityManager em;

    public TicketRepository(EntityManager em) {
        this.em = em;
    }

    public List<Ticket> findByObject(String objeto) {
        return em.createQuery("FROM Ticket t WHERE t.objeto = :objeto", Ticket.class)
                .setParameter("objeto", objeto)
                .getResultList();
    }

    public List<Ticket> findByCriador(String criador) {
        return em.createQuery("FROM Ticket t WHERE t.criador = :criador", Ticket.class)
                .setParameter("criador", criador)
                .getResultList();
    }

    public List<Ticket> findByDestinatario(String destinatario) {
        return em.createQuery("FROM Ticket t WHERE t.destinatario = :destinatario", Ticket.class)
                .setParameter("destinatario", destinatario)
                .getResultList();
    }

    public List<Ticket> findAll() {
        return em.createQuery("FROM Ticket t", Ticket.class)
                .getResultList();
    }

    @Transactional
    public void save(Ticket ticket) {
        if (ticket.getId() == null) {
            em.persist(ticket); // insert
        } else {
            em.merge(ticket); // update
        }
    }
}
