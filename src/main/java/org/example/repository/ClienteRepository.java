package org.example.repository;

import org.example.models.Cliente;
import org.hibernate.Session;

import java.util.Optional;

public class ClienteRepository {

    private final Session session;

    public ClienteRepository(Session session) {
        this.session = session;
    }

    public Cliente save(Cliente cliente) {
        session.persist(cliente);
        return cliente;
    }

    public Optional<Cliente> findById(Integer id) {
        return Optional.ofNullable(session.find(Cliente.class, id));
    }

    public Optional<Cliente> findFichaCompletaById(Integer id) {
        String hql = "SELECT DISTINCT c FROM Cliente c LEFT JOIN FETCH c.citas WHERE c.id = :id";
        return session.createQuery(hql, Cliente.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }
}
