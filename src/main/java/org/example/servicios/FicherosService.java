package org.example.servicios;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.records.ClienteJson;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class FicherosService {

    private final ObjectMapper mapper;

    public FicherosService() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    public List<ClienteJson> leerClientes(String recurso) throws IOException {
        try (InputStream entrada = getClass().getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new FileNotFoundException("No se encuentra el recurso " + recurso);
            }
            return mapper.readValue(entrada, new TypeReference<List<ClienteJson>>() {
            });
        }
    }
}