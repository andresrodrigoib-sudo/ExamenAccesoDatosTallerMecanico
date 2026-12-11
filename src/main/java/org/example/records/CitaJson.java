package org.example.records;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CitaJson(Integer id, LocalDate fecha, String motivo, BigDecimal importe) {
}