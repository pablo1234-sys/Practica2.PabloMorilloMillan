package es.studium.hotel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class ClientePersistenciaPMM {
    private static final Set<String> CAMPOS = Set.of(
            "idCliente", "nombre", "apellidos", "email", "dni", "clave");

    private ClientePersistenciaPMM() {
    }

    private static Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                System.getenv().getOrDefault("HOTEL_DB_URL", "jdbc:mysql://127.0.0.1:3306/hotelPMM?connectTimeout=5000&socketTimeout=10000"),
                System.getenv().getOrDefault("HOTEL_DB_USER", "hotel_app"),
                System.getenv().getOrDefault("HOTEL_DB_PASSWORD", ""));
    }

    public static int crearCliente(String nombre, String apellidos, String email,
                                   String dni, String clave) {
        String sql = "INSERT INTO clientePMM (nombre, apellidos, email, dni, clave) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, nombre);
            sentencia.setString(2, apellidos);
            sentencia.setString(3, email);
            sentencia.setString(4, dni);
            sentencia.setString(5, clave);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
                throw new IllegalStateException("MySQL no devolvió el identificador generado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al crear el cliente.", e);
        }
    }

    public static String leerCliente(int idCliente, String campo) {
        validarCampo(campo);
        String sql = "SELECT " + campo + " FROM clientePMM WHERE idCliente = ?";
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCliente);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? resultado.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al leer el cliente.", e);
        }
    }

    public static boolean actualizarCliente(int idCliente, String campo, String nuevoValor) {
        validarCampo(campo);
        String sql = "UPDATE clientePMM SET " + campo + " = ? WHERE idCliente = ?";
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            if ("idCliente".equals(campo)) {
                sentencia.setInt(1, Integer.parseInt(nuevoValor));
            } else {
                sentencia.setString(1, nuevoValor);
            }
            sentencia.setInt(2, idCliente);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al actualizar el cliente.", e);
        }
    }

    public static boolean eliminarCliente(int idCliente) {
        String sql = "DELETE FROM clientePMM WHERE idCliente = ?";
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCliente);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al eliminar el cliente.", e);
        }
    }

    public static List<ClientePMM> listarClientes() {
        String sql = "SELECT idCliente, nombre, apellidos, email, dni FROM clientePMM ORDER BY idCliente";
        List<ClientePMM> clientes = new ArrayList<>();
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                clientes.add(new ClientePMM(resultado.getInt("idCliente"), resultado.getString("nombre"),
                        resultado.getString("apellidos"), resultado.getString("email"), resultado.getString("dni"),
                        null));
            }
            return List.copyOf(clientes);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar la lista de clientes.", e);
        }
    }

    public static boolean actualizarCliente(ClientePMM cliente) {
        String sql = "UPDATE clientePMM SET nombre = ?, apellidos = ?, email = ?, dni = ?, "
                + "clave = COALESCE(?, clave) WHERE idCliente = ?";
        try (Connection conexion = conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getApellidos());
            sentencia.setString(3, cliente.getEmail());
            sentencia.setString(4, cliente.getDni());
            sentencia.setString(5, cliente.getClave());
            sentencia.setInt(6, cliente.getIdCliente());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar los datos del cliente.", e);
        }
    }

    private static void validarCampo(String campo) {
        if (campo == null || !CAMPOS.contains(campo)) {
            throw new IllegalArgumentException("La columna solicitada no existe.");
        }
    }
}
