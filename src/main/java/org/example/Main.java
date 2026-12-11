package org.example;

import org.example.entidades.Cita;
import org.example.entidades.Cliente;
import org.example.records.ClienteJson;
import org.example.servicios.FicherosService;
import org.example.servicios.HibernateService;
import org.example.servicios.JdbcService;

import java.math.BigDecimal;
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
            int citaId = jdbc.registrarCita(1, LocalDate.of(2026, 12, 10), "Revisión de frenos", new BigDecimal("120.00"));
            System.out.println("Cita registrada con id " + citaId);
            jdbc.facturacionPorCliente()
                    .forEach((id, total) -> System.out.println("Cliente " + id + ": " + total));
        }


        try (HibernateService hibernate = new HibernateService()) {
            Cliente nuevo = new Cliente("Talleres Ortega", "Empresa", LocalDate.of(2026, 12, 1),
                    "Pablo Ortega", "611000111", LocalDate.of(2026, 12, 5));
            nuevo.addCita(new Cita(LocalDate.of(2026, 12, 5), "Cambio de correa de distribución", new BigDecimal("320.00")));
            nuevo.addCita(new Cita(LocalDate.of(2026, 12, 2), "Diagnosis electrónica", new BigDecimal("60.00")));
            System.out.println("Cliente guardado con id " + hibernate.guardarClienteConCitas(nuevo));        }
    }
}