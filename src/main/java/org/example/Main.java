package org.example;

import org.example.records.ClienteJson;
import org.example.servicios.FicherosService;
import org.example.servicios.JdbcService;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        FicherosService ficheros = new FicherosService();

        List<ClienteJson> clientes = ficheros.leerClientes("/clientes.json");
        clientes.forEach(c -> System.out.println(c.nombre() + " - " + c.citas().size() + " citas"));

        System.out.println(ficheros.generarAgenda(clientes, LocalDate.of(2026, 2, 18)));
        System.out.println(ficheros.generarAgenda(clientes, LocalDate.of(2026, 1, 1)));

        try (JdbcService jdbc = new JdbcService()) {
            System.out.println("Insertados: " + jdbc.importarClientes(clientes));
            System.out.println("Insertados: " + jdbc.importarClientes(clientes));
        }
    }
}