package org.example.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CitaJsonRecord(
        LocalDate fecha,
        String motivo,
        BigDecimal importe
) {
}