package org.example.servicios;

import org.example.records.CitaJson;
import org.example.records.ClienteJson;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcService implements AutoCloseable {

    private static final String URL = "jdbc:mysql://localhost:3307/AccesoDatos?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    private final Connection conexion;

    public JdbcService() throws SQLException {
        this.conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public int importarClientes(List<ClienteJson> clientes) throws SQLException {
        String existe = "SELECT COUNT(*) FROM cliente WHERE nombre = ? AND persona_contacto = ?";
        String insertCliente = "INSERT INTO cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita) VALUES (?, ?, ?, ?, ?, ?)";
        String insertCita = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";
        int insertados = 0;

        conexion.setAutoCommit(false);
        try (PreparedStatement psExiste = conexion.prepareStatement(existe);
             PreparedStatement psCliente = conexion.prepareStatement(insertCliente, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement psCita = conexion.prepareStatement(insertCita)) {

            for (ClienteJson cliente : clientes) {
                psExiste.setString(1, cliente.nombre());
                psExiste.setString(2, cliente.personaContacto());
                try (ResultSet resultado = psExiste.executeQuery()) {
                    resultado.next();
                    if (resultado.getInt(1) > 0) {
                        continue;
                    }
                }

                psCliente.setString(1, cliente.nombre());
                psCliente.setString(2, cliente.tipo());
                psCliente.setDate(3, aFecha(cliente.fechaAlta()));
                psCliente.setString(4, cliente.personaContacto());
                psCliente.setString(5, cliente.telefonoContacto());
                psCliente.setDate(6, aFecha(cliente.ultimaCita()));
                psCliente.executeUpdate();

                int clienteId;
                try (ResultSet claves = psCliente.getGeneratedKeys()) {
                    claves.next();
                    clienteId = claves.getInt(1);
                }

                for (CitaJson cita : cliente.citas()) {
                    psCita.setDate(1, aFecha(cita.fecha()));
                    psCita.setString(2, cita.motivo());
                    psCita.setBigDecimal(3, cita.importe());
                    psCita.setInt(4, clienteId);
                    psCita.addBatch();
                }
                psCita.executeBatch();
                insertados++;
            }
            conexion.commit();
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.setAutoCommit(true);
        }
        return insertados;
    }
    public int registrarCita(int clienteId, LocalDate fecha, String motivo, BigDecimal importe) throws SQLException {
        String insertCita = "INSERT INTO cita (fecha, motivo, importe, cliente_id) VALUES (?, ?, ?, ?)";
        String updateCliente = "UPDATE cliente SET ultima_cita = ? WHERE id = ? AND (ultima_cita IS NULL OR ultima_cita < ?)";

        conexion.setAutoCommit(false);
        try (PreparedStatement psCita = conexion.prepareStatement(insertCita, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement psCliente = conexion.prepareStatement(updateCliente)) {

            psCita.setDate(1, aFecha(fecha));
            psCita.setString(2, motivo);
            psCita.setBigDecimal(3, importe);
            psCita.setInt(4, clienteId);
            psCita.executeUpdate();

            int citaId;
            try (ResultSet claves = psCita.getGeneratedKeys()) {
                claves.next();
                citaId = claves.getInt(1);
            }

            psCliente.setDate(1, aFecha(fecha));
            psCliente.setInt(2, clienteId);
            psCliente.setDate(3, aFecha(fecha));
            psCliente.executeUpdate();

            conexion.commit();
            return citaId;
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.setAutoCommit(true);
        }
    }
    public Map<Integer, BigDecimal> facturacionPorCliente() throws SQLException {
        String consulta = "SELECT c.id, COALESCE(SUM(ci.importe), 0) AS total "
                + "FROM cliente c LEFT JOIN cita ci ON ci.cliente_id = c.id "
                + "GROUP BY c.id ORDER BY c.id";
        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();
        try (PreparedStatement ps = conexion.prepareStatement(consulta);
             ResultSet resultado = ps.executeQuery()) {
            while (resultado.next()) {
                facturacion.put(resultado.getInt("id"), resultado.getBigDecimal("total"));
            }
        }
        return facturacion;
    }

    private Date aFecha(LocalDate fecha) {
        return fecha == null ? null : Date.valueOf(fecha);
    }

    @Override
    public void close() throws SQLException {
        conexion.close();
    }
}