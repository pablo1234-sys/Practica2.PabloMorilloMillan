package es.studium.hotel;

import static es.studium.hotel.ClientePersistenciaPMM.actualizarCliente;
import static es.studium.hotel.ClientePersistenciaPMM.crearCliente;
import static es.studium.hotel.ClientePersistenciaPMM.eliminarCliente;
import static es.studium.hotel.ClientePersistenciaPMM.leerCliente;

public final class TestHotelPMM {
    private TestHotelPMM() {
    }

    public static void main(String[] args) {
        if (args.length != 0 && args.length != 2) {
            throw new IllegalArgumentException("Indique el nombre y los apellidos como dos argumentos.");
        }
        String nombre = args.length == 2 ? args[0] : "Daniel";
        String apellidos = args.length == 2 ? args[1] : "Sierra Martín";
        ClientePMM[] clientes = {
            new ClientePMM(0, nombre, apellidos, "cliente1@example.test", "00000001R", "demo-1"),
            new ClientePMM(0, "Inés", "López del Río", "cliente2@example.test", "00000002W", "demo-2"),
            new ClientePMM(0, "Hugo", "Pérez Vidal", "cliente3@example.test", "00000003A", "demo-3")
        };

        System.out.println("CREAR Y LEER | Tres clientes");
        for (ClientePMM cliente : clientes) {
            int id = crearCliente(cliente.getNombre(), cliente.getApellidos(),
                    cliente.getEmail(), cliente.getDni(), cliente.getClave());
            cliente.setIdCliente(id);
            mostrarCliente(id);
        }

        int idActualizado = clientes[1].getIdCliente();
        String emailAnterior = leerCliente(idActualizado, "email");
        String emailNuevo = "ines.actualizado@example.test";
        boolean actualizado = actualizarCliente(idActualizado, "email", emailNuevo);
        String emailGuardado = leerCliente(idActualizado, "email");
        System.out.printf("%nACTUALIZAR | ID %d | resultado %b%n", idActualizado, actualizado);
        System.out.printf("Antes: %s%nDespués: %s%n", emailAnterior, emailGuardado);
        if (!actualizado || !emailNuevo.equals(emailGuardado)) {
            throw new IllegalStateException("La actualización no se verificó en la base de datos.");
        }

        int idEliminado = clientes[2].getIdCliente();
        boolean eliminado = eliminarCliente(idEliminado);
        boolean existe = leerCliente(idEliminado, "idCliente") != null;
        System.out.printf("%nELIMINAR | ID %d | resultado %b%n", idEliminado, eliminado);
        System.out.println("¿Existe tras el borrado? " + existe);
        if (!eliminado || existe) {
            throw new IllegalStateException("El borrado no se verificó en la base de datos.");
        }

        System.out.println("\nESTADO FINAL | Clientes que conserva esta ejecución");
        mostrarCliente(clientes[0].getIdCliente());
        mostrarCliente(idActualizado);
    }

    private static void mostrarCliente(int id) {
        System.out.printf("ID %s | %s %s | %s | DNI %s%n",
                leerCliente(id, "idCliente"), leerCliente(id, "nombre"),
                leerCliente(id, "apellidos"), leerCliente(id, "email"), leerCliente(id, "dni"));
    }
}
