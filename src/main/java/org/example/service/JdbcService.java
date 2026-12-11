package org.example.service;

import org.example.config.DatabaseConfig;
import org.example.models.Cita;
import org.example.models.CitaJsonRecord;
import org.example.models.ClienteJsonRecord;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    // H3: Importar JSON insertando solo clientes que no existan (mismo nombre y persona_contacto)
    public int importarClientes(List<ClienteJsonRecord> clientes) {
        String sqlExiste = "SELECT id FROM cliente WHERE nombre = ? AND persona_contacto = ?";
        String sqlInsertCliente = "INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlInsertCita = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";

        int insertados = 0;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psExiste = conn.prepareStatement(sqlExiste);
                 PreparedStatement psCliente = conn.prepareStatement(sqlInsertCliente, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psCita = conn.prepareStatement(sqlInsertCita)) {

                for (ClienteJsonRecord c : clientes) {
                    psExiste.setString(1, c.nombre());
                    psExiste.setString(2, c.personaContacto());

                    try (ResultSet rs = psExiste.executeQuery()) {
                        if (rs.next()) {
                            continue;
                        }
                    }

                    LocalDate ultimaCita = null;
                    if (c.citas() != null) {
                        for (CitaJsonRecord cita : c.citas()) {
                            if (cita.fecha() != null && (ultimaCita == null || cita.fecha().isAfter(ultimaCita))) {
                                ultimaCita = cita.fecha();
                            }
                        }
                    }

                    psCliente.setString(1, c.nombre());
                    psCliente.setString(2, c.tipo());
                    psCliente.setDate(3, c.fechaAlta() != null ? Date.valueOf(c.fechaAlta()) : null);
                    psCliente.setString(4, c.personaContacto());
                    psCliente.setString(5, c.telefonoContacto());
                    psCliente.setDate(6, ultimaCita != null ? Date.valueOf(ultimaCita) : null);
                    psCliente.executeUpdate();

                    int nuevoClienteId;
                    try (ResultSet keys = psCliente.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se obtuvo el ID generado para el cliente " + c.nombre());
                        }
                        nuevoClienteId = keys.getInt(1);
                    }

                    if (c.citas() != null) {
                        for (CitaJsonRecord cita : c.citas()) {
                            if (cita.fecha() == null || cita.importe() == null) {
                                throw new SQLException("Cita sin fecha o importe para el cliente " + c.nombre());
                            }
                            psCita.setDate(1, Date.valueOf(cita.fecha()));
                            psCita.setString(2, cita.motivo());
                            psCita.setBigDecimal(3, cita.importe());
                            psCita.setInt(4, nuevoClienteId);
                            psCita.addBatch();
                        }
                        psCita.executeBatch();
                        psCita.clearBatch();
                    }

                    insertados++;
                }

                conn.commit();
                return insertados;
            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException("Error al importar clientes por JDBC", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC en importarClientes", e);
        }
    }

    // H4: Registrar una cita para un cliente existente y actualizar ultima_cita (todo o nada)
    public void registrarCita(int clienteId, Cita cita) {
        if (cita == null || cita.getFecha() == null || cita.getImporte() == null) {
            throw new IllegalArgumentException("La cita debe tener fecha e importe");
        }
        String sqlExisteCliente = "SELECT ultima_cita FROM cliente WHERE id = ?";
        String sqlInsertCita = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";
        String sqlUpdateCliente = "UPDATE cliente SET ultima_cita = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psSelect = conn.prepareStatement(sqlExisteCliente);
                 PreparedStatement psInsert = conn.prepareStatement(sqlInsertCita);
                 PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateCliente)) {

                psSelect.setInt(1, clienteId);
                LocalDate ultimaActual;
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("No existe el cliente con id " + clienteId);
                    }
                    Date fechaDb = rs.getDate("ultima_cita");
                    ultimaActual = fechaDb != null ? fechaDb.toLocalDate() : null;
                }

                psInsert.setDate(1, Date.valueOf(cita.getFecha()));
                psInsert.setString(2, cita.getMotivo());
                psInsert.setBigDecimal(3, cita.getImporte());
                psInsert.setInt(4, clienteId);
                psInsert.executeUpdate();

                LocalDate nuevaUltima = cita.getFecha();
                if (ultimaActual != null && ultimaActual.isAfter(nuevaUltima)) {
                    nuevaUltima = ultimaActual;
                }

                psUpdate.setDate(1, Date.valueOf(nuevaUltima));
                psUpdate.setInt(2, clienteId);
                psUpdate.executeUpdate();

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException("Error en registrarCita; transacción revertida", e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error de conexión JDBC en registrarCita", e);
        }
    }

    // H5: Importe total facturado por cada cliente, identificado por su id
    public Map<Integer, BigDecimal> facturacionPorCliente() {
        String sql = """
                SELECT c.id, COALESCE(SUM(ci.importe), 0.00) AS total_facturado
                FROM cliente c
                LEFT JOIN cita ci ON ci.cliente_id = c.id
                GROUP BY c.id
                ORDER BY c.id
                """;

        Map<Integer, BigDecimal> resultado = new LinkedHashMap<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultado.put(rs.getInt("id"), rs.getBigDecimal("total_facturado"));
            }
            return resultado;
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar facturación por cliente", e);
        }
    }
}