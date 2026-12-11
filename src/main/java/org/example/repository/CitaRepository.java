package org.example.repository;

import org.example.models.Cita;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class CitaRepository {

    private final Session session;

    public CitaRepository(Session session) {
        this.session = session;
    }

    public Optional<Cita> findById(Integer id) {
        return Optional.ofNullable(session.find(Cita.class, id));
    }

    public List<Cita> findCaras(BigDecimal importeMinimo) {
        String hql = """
                SELECT ci FROM Cita ci
                JOIN FETCH ci.cliente c
                WHERE ci.importe > :minimo
                ORDER BY ci.importe DESC, ci.id DESC
                """;
        return session.createQuery(hql, Cita.class)
                .setParameter("minimo", importeMinimo)
                .getResultList();
    }
}
