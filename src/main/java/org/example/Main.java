package org.example;

import org.example.records.ClienteJson;
import org.example.servicios.FicherosService;

import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        FicherosService ficheros = new FicherosService();

        List<ClienteJson> clientes = ficheros.leerClientes("/clientes.json");
        clientes.forEach(c -> System.out.println(c.nombre() + " - " + c.citas().size() + " citas"));
    }
}