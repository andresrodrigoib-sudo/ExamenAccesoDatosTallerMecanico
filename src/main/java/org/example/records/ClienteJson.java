package org.example.records;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteJson(Integer id,
                          String nombre,
                          String tipo,
                          LocalDate fechaAlta,
                          String personaContacto,
                          String telefonoContacto,
                          LocalDate ultimaCita,
                          List<CitaJson> citas) {

    public ClienteJson {
        citas = citas == null ? List.of() : citas;
    }
}