package org.example.service;

import org.example.config.HibernateUtil;
import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.repository.CitaRepository;
import org.example.repository.ClienteRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HibernateService {

    // H6: Guardar un cliente nuevo junto con sus citas en una sola operación
    public Cliente guardarClienteConCitas(Cliente cliente, List<Cita> citas) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            ClienteRepository clienteRepo = new ClienteRepository(session);

            if (citas != null) {
                for (Cita cita : citas) {
                    cliente.addCita(cita);
                }
            }

            clienteRepo.save(cliente);
            tx.commit();
            return cliente;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al guardar cliente con citas", e);
        }
    }

    // H7: Ver la ficha completa de un cliente con todas sus citas
    public Optional<Cliente> buscarFichaCompleta(int clienteId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            ClienteRepository clienteRepo = new ClienteRepository(session);
            return clienteRepo.findFichaCompletaById(clienteId);
        }
    }

    // H8: Mover una cita a otro cliente conservando fecha, motivo e importe
    public boolean moverCita(int citaId, int clienteDestinoId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            CitaRepository citaRepo = new CitaRepository(session);
            ClienteRepository clienteRepo = new ClienteRepository(session);

            Optional<Cita> citaOpt = citaRepo.findById(citaId);
            Optional<Cliente> destinoOpt = clienteRepo.findById(clienteDestinoId);

            if (citaOpt.isEmpty() || destinoOpt.isEmpty()) {
                tx.rollback();
                return false;
            }

            Cita cita = citaOpt.get();
            Cliente destino = destinoOpt.get();
            Cliente origen = cita.getCliente();

            if (origen != null && origen.getId().equals(destino.getId())) {
                tx.commit();
                return true;
            }

            if (origen != null) {
                origen.getCitas().remove(cita);
            }

            cita.setCliente(destino);
            if (!destino.getCitas().contains(cita)) {
                destino.getCitas().add(cita);
            }

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.getStatus().canRollback()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al mover la cita", e);
        }
    }

    // H9: Listar citas con importe > parámetro, mostrando fecha, motivo, importe, cliente y personaContacto, ordenadas de mayor a menor
    public List<Cita> citasCaras(BigDecimal importeMinimo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CitaRepository citaRepo = new CitaRepository(session);
            return citaRepo.findCaras(importeMinimo);
        }
    }
}
