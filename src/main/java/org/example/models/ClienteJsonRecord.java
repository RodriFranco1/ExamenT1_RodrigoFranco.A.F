package org.example.models;

import java.time.LocalDate;
import java.util.List;

public record ClienteJsonRecord(
        String nombre,
        String tipo,
        LocalDate fechaAlta,
        String personaContacto,
        String telefonoContacto,
        List<CitaJsonRecord> citas
) {
}
