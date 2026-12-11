package org.example.service;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.ClienteJsonRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class FicherosService {

    private final ObjectMapper mapper;

    public FicherosService() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    // H1: Cargar clientes.json en memoria
    public List<ClienteJsonRecord> leerClientes(Path rutaJson) {
        try {
            return mapper.readValue(rutaJson.toFile(), new TypeReference<List<ClienteJsonRecord>>() {
            });
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el fichero JSON: " + rutaJson, e);
        }
    }

    // H2: Generar fichero de texto con la agenda de un día ordenada por nombre de cliente
    public Path generarAgenda(List<ClienteJsonRecord> clientes, LocalDate fecha, Path rutaSalida) {
        record EntradaAgenda(String nombreCliente, String motivo) {
        }

        List<EntradaAgenda> citasDelDia = clientes.stream()
                .filter(c -> c.citas() != null)
                .flatMap(c -> c.citas().stream()
                        .filter(cita -> fecha.equals(cita.fecha()))
                        .map(cita -> new EntradaAgenda(c.nombre(), cita.motivo())))
                .sorted(Comparator.comparing(EntradaAgenda::nombreCliente, String.CASE_INSENSITIVE_ORDER))
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append("AGENDA DEL ").append(fecha).append(System.lineSeparator());
        sb.append("====================").append(System.lineSeparator());

        if (citasDelDia.isEmpty()) {
            sb.append("No hay citas programadas para esta fecha.").append(System.lineSeparator());
        } else {
            for (EntradaAgenda entrada : citasDelDia) {
                sb.append(entrada.nombreCliente())
                        .append(" - ")
                        .append(entrada.motivo())
                        .append(System.lineSeparator());
            }
        }

        sb.append(System.lineSeparator())
                .append("Total de citas: ")
                .append(citasDelDia.size())
                .append(System.lineSeparator());

        try {
            if (rutaSalida.getParent() != null) {
                Files.createDirectories(rutaSalida.getParent());
            }
            Files.writeString(rutaSalida, sb.toString(), StandardCharsets.UTF_8);
            return rutaSalida;
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir la agenda en: " + rutaSalida, e);
        }
    }
}