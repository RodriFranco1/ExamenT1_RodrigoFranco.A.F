package org.example.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CitaJsonRecord(
        LocalDate fecha,
        String motivo,
        BigDecimal importe
) {
}