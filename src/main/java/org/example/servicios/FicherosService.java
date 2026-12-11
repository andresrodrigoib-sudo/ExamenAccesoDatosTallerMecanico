package org.example.servicios;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.records.ClienteJson;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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
    public Path generarAgenda(List<ClienteJson> clientes, LocalDate dia) throws IOException {
        List<LineaAgenda> lineas = clientes.stream()
                .flatMap(cliente -> cliente.citas().stream()
                        .filter(cita -> dia.equals(cita.fecha()))
                        .map(cita -> new LineaAgenda(cliente.nombre(), cita.motivo())))
                .sorted(Comparator.comparing(LineaAgenda::cliente))
                .toList();

        List<String> contenido = new ArrayList<>();
        contenido.add("AGENDA DEL " + dia);
        contenido.add("=".repeat(21));
        if (lineas.isEmpty()) {
            contenido.add("No hay citas para este día");
        } else {
            lineas.forEach(linea -> contenido.add(linea.cliente() + " - " + linea.motivo()));
        }
        contenido.add("");
        contenido.add("Total de citas: " + lineas.size());

        Path ruta = Path.of("agenda-" + dia + ".txt");
        Files.write(ruta, contenido, StandardCharsets.UTF_8);
        return ruta;
    }

    private record LineaAgenda(String cliente, String motivo) {
    }
}
