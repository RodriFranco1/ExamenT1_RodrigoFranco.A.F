package org.example;

import org.example.config.HibernateUtil;
import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.models.ClienteJsonRecord;
import org.example.service.FicherosService;
import org.example.service.HibernateService;
import org.example.service.JdbcService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        FicherosService ficherosService = new FicherosService();
        JdbcService jdbcService = new JdbcService();
        HibernateService hibernateService = new HibernateService();

        try {
            // H1: Leer clientes.json
            List<ClienteJsonRecord> clientesJson = ficherosService.leerClientes(Path.of("clientes.json"));
            System.out.println("H1 -> Clientes leídos del JSON: " + clientesJson.size());

            // H2: Generar agenda de un día concreto ordenada por nombre de cliente
            LocalDate diaAgenda = LocalDate.of(2025, 3, 5);
            Path agendaGenerada = ficherosService.generarAgenda(
                    clientesJson,
                    diaAgenda,
                    Path.of("agenda_" + diaAgenda + ".txt")
            );
            System.out.println("H2 -> Agenda generada en: " + agendaGenerada.toAbsolutePath());

            // H3: Importar clientes por JDBC evitando duplicados (segunda llamada inserta 0)
            int primeraImportacion = jdbcService.importarClientes(clientesJson);
            int segundaImportacion = jdbcService.importarClientes(clientesJson);
            System.out.println("H3 -> Insertados 1ª vez: " + primeraImportacion + " | 2ª vez: " + segundaImportacion);

            // H4: Registrar cita para un cliente existente y actualizar ultima_cita
            Cita citaExtra = Cita.builder()
                    .fecha(LocalDate.of(2025, 4, 10))
                    .motivo("Cambio de distribución")
                    .importe(new BigDecimal("480.00"))
                    .build();
            jdbcService.registrarCita(1, citaExtra);
            System.out.println("H4 -> Cita registrada y ultima_cita actualizada para cliente id=1");

            // H5: Facturación total por cliente
            System.out.println("H5 -> Facturación por cliente: " + jdbcService.facturacionPorCliente());

            // H6: Guardar cliente nuevo con sus citas con Hibernate
            Cliente nuevoCliente = Cliente.builder()
                    .nombre("Talleres del Sur")
                    .tipo("Empresa")
                    .fechaAlta(LocalDate.of(2024, 1, 15))
                    .personaContacto("Lucía Navarro")
                    .telefonoContacto("611223344")
                    .build();

            Cita c1 = Cita.builder()
                    .fecha(LocalDate.of(2025, 5, 2))
                    .motivo("Alineación y neumáticos")
                    .importe(new BigDecimal("210.00"))
                    .build();

            Cita c2 = Cita.builder()
                    .fecha(LocalDate.of(2025, 5, 18))
                    .motivo("Revisión pre-ITV")
                    .importe(new BigDecimal("95.00"))
                    .build();

            hibernateService.guardarClienteConCitas(nuevoCliente, List.of(c1, c2));
            System.out.println("H6 -> Cliente guardado con ID: " + nuevoCliente.getId());

            // H7: Buscar ficha completa del cliente con todas sus citas
            hibernateService.buscarFichaCompleta(nuevoCliente.getId()).ifPresent(cliente -> {
                System.out.println("H7 -> Ficha completa de " + cliente.getNombre() + " (citas: " + cliente.getCitas().size() + ")");
                cliente.getCitas().forEach(cita -> System.out.println(
                        "   * Cita #" + cita.getId() + " | " + cita.getFecha() + " | " + cita.getMotivo() + " | " + cita.getImporte() + "€"
                ));
            });

            // H8: Mover una cita a otro cliente
            boolean movida = hibernateService.moverCita(c2.getId(), 1);
            System.out.println("H8 -> Cita #" + c2.getId() + " movida al cliente 1: " + movida);

            // H9: Listar citas caras por encima de un importe mínimo
            System.out.println("H9 -> Citas con importe > 150.00€:");
            hibernateService.citasCaras(new BigDecimal("150.00")).forEach(cita -> System.out.printf(
                    Locale.US,
                    "   * %s | %s | %.2f€ | Cliente: %s | Contacto: %s%n",
                    cita.getFecha(),
                    cita.getMotivo(),
                    cita.getImporte(),
                    cita.getCliente().getNombre(),
                    cita.getCliente().getPersonaContacto()
            ));
        } finally {
            HibernateUtil.close();
        }
    }
}