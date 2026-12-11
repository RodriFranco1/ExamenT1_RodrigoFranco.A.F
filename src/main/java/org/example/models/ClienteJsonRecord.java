package org.example.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteJsonRecord(
        String nombre,
        String tipo,
        LocalDate fechaAlta,
        String personaContacto,
        String telefonoContacto,
        List<CitaJsonRecord> citas
) {
}
