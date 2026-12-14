package es.studium.hotel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public final class VentanaHotelPMM extends JFrame {
    private final JTextField nombre = new JTextField();
    private final JTextField apellidos = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField dni = new JTextField();
    private final JPasswordField clave = new JPasswordField();
    private final JLabel estado = new JLabel("Conectando con MySQL…");
    private final JButton crear = new JButton("Crear cliente");
    private final JButton actualizar = new JButton("Guardar cambios");
    private final JButton eliminar = new JButton("Eliminar cliente");
    private final JButton recargar = new JButton("Recargar");
    private final JButton limpiar = new JButton("Limpiar formulario");

    private static final String[] COLUMNAS = {"ID", "Nombre", "Apellidos", "Correo electrónico", "DNI"};
    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private List<ClientePMM> clientes = List.of();
    private boolean ocupado;

    public VentanaHotelPMM() {
        super("Hotel | Gestión de clientes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contenido.add(crearFormulario(), BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        contenido.add(estado, BorderLayout.SOUTH);
        setContentPane(contenido);
        setMinimumSize(new Dimension(810, 475));
        setSize(930, 525);
        setLocationRelativeTo(null);
        ejecutar(() -> "Clientes cargados.");
    }

    private JPanel crearFormulario() {
        JPanel campos = new JPanel(new GridLayout(5, 2, 8, 6));
        agregarCampo(campos, "Nombre", nombre);
        agregarCampo(campos, "Apellidos", apellidos);
        agregarCampo(campos, "Correo electrónico", email);
        agregarCampo(campos, "DNI", dni);
        agregarCampo(campos, "Clave (vacía al editar para conservarla)", clave);

        crear.addActionListener(evento -> guardar(false));
        actualizar.addActionListener(evento -> guardar(true));
        eliminar.addActionListener(evento -> borrar());
        recargar.addActionListener(evento -> ejecutar(() -> "Clientes recargados."));
        limpiar.addActionListener(evento -> limpiarFormulario());

        JPanel botones = new JPanel();
        for (JButton boton : new JButton[]{crear, actualizar, eliminar, recargar, limpiar}) {
            botones.add(boton);
        }
        JPanel formulario = new JPanel(new BorderLayout(0, 8));
        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(botones, BorderLayout.SOUTH);
        return formulario;
    }

    private void agregarCampo(JPanel panel, String texto, JTextField campo) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setLabelFor(campo);
        panel.add(etiqueta);
        panel.add(campo);
    }

    private ClientePMM clienteSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : clientes.get(tabla.convertRowIndexToModel(fila));
    }

    private void cargarSeleccion() {
        ClientePMM cliente = clienteSeleccionado();
        if (cliente != null) {
            nombre.setText(cliente.getNombre());
            apellidos.setText(cliente.getApellidos());
            email.setText(cliente.getEmail());
            dni.setText(cliente.getDni());
            clave.setText("");
        }
        actualizarControles();
    }

    private void limpiarFormulario() {
        tabla.clearSelection();
        nombre.setText("");
        apellidos.setText("");
        email.setText("");
        dni.setText("");
        clave.setText("");
        nombre.requestFocusInWindow();
    }

    private void actualizarControles() {
        boolean seleccionado = tabla.getSelectedRow() >= 0;
        crear.setEnabled(!ocupado && !seleccionado);
        actualizar.setEnabled(!ocupado && seleccionado);
        eliminar.setEnabled(!ocupado && seleccionado);
        recargar.setEnabled(!ocupado);
        limpiar.setEnabled(!ocupado);
        tabla.setEnabled(!ocupado);
        for (JTextField campo : new JTextField[]{nombre, apellidos, email, dni, clave}) {
            campo.setEnabled(!ocupado);
        }
    }

    private ClientePMM leerFormulario(int id) {
        String valorNombre = nombre.getText().strip();
        String valorApellidos = apellidos.getText().strip();
        String valorEmail = email.getText().strip();
        String valorDni = dni.getText().strip();
        char[] caracteres = clave.getPassword();
        String valorClave = new String(caracteres);
        java.util.Arrays.fill(caracteres, '\0');

        if (valorNombre.isEmpty() || valorNombre.length() > 80
                || valorApellidos.isEmpty() || valorApellidos.length() > 120) {
            throw new IllegalArgumentException("Indique nombre (hasta 80) y apellidos (hasta 120 caracteres).");
        }
        if (valorEmail.length() > 254 || !valorEmail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Indique un correo electrónico válido.");
        }
        if (!valorDni.matches("[0-9]{8}[A-Za-z]")) {
            throw new IllegalArgumentException("Indique un DNI con ocho cifras y una letra.");
        }
        if ((id == 0 && valorClave.isBlank()) || valorClave.length() > 255) {
            throw new IllegalArgumentException("La clave es obligatoria al crear y admite hasta 255 caracteres.");
        }
        return new ClientePMM(id, valorNombre, valorApellidos, valorEmail,
                valorDni.toUpperCase(java.util.Locale.ROOT), valorClave.isEmpty() ? null : valorClave);
    }

    private void guardar(boolean edicion) {
        ClientePMM seleccionado = clienteSeleccionado();
        if (edicion && seleccionado == null) {
            return;
        }
        ClientePMM datos;
        try {
            datos = leerFormulario(edicion ? seleccionado.getIdCliente() : 0);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Revisar datos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ejecutar(() -> {
            if (edicion) {
                boolean actualizado = ClientePersistenciaPMM.actualizarCliente(datos);
                return actualizado ? "Cambios guardados para el cliente " + datos.getIdCliente() + "."
                        : "El cliente ya no existe.";
            }
            int id = ClientePersistenciaPMM.crearCliente(datos.getNombre(), datos.getApellidos(),
                    datos.getEmail(), datos.getDni(), datos.getClave());
            return "Cliente " + id + " creado.";
        });
    }

    private void borrar() {
        ClientePMM cliente = clienteSeleccionado();
        if (cliente == null) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Eliminar al cliente " + cliente.getIdCliente() + "?",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            ejecutar(() -> ClientePersistenciaPMM.eliminarCliente(cliente.getIdCliente())
                    ? "Cliente " + cliente.getIdCliente() + " eliminado." : "El cliente ya no existe.");
        }
    }

    private void ejecutar(Callable<String> operacion) {
        ocupado = true;
        actualizarControles();
        estado.setText("Consultando MySQL…");
        new SwingWorker<Resultado, Void>() {
            @Override
            protected Resultado doInBackground() throws Exception {
                String mensaje = operacion.call();
                try {
                    return new Resultado(mensaje, ClientePersistenciaPMM.listarClientes());
                } catch (IllegalStateException ex) {
                    throw new IllegalStateException(mensaje + " Error al recargar la tabla.", ex);
                }
            }

            @Override
            protected void done() {
                try {
                    Resultado resultado = get();
                    mostrarClientes(resultado.clientes());
                    estado.setText(resultado.mensaje());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    estado.setText("Operación interrumpida.");
                } catch (ExecutionException ex) {
                    estado.setText(ex.getCause().getMessage());
                    JOptionPane.showMessageDialog(VentanaHotelPMM.this, ex.getCause().getMessage(),
                            "Error de acceso a MySQL", JOptionPane.ERROR_MESSAGE);
                } finally {
                    ocupado = false;
                    actualizarControles();
                }
            }
        }.execute();
    }

    private void mostrarClientes(List<ClientePMM> resultados) {
        limpiarFormulario();
        clientes = resultados;
        Object[][] filas = new Object[clientes.size()][];
        for (int i = 0; i < clientes.size(); i++) {
            ClientePMM cliente = clientes.get(i);
            filas[i] = new Object[]{cliente.getIdCliente(), cliente.getNombre(),
                    cliente.getApellidos(), cliente.getEmail(), cliente.getDni()};
        }
        modelo.setDataVector(filas, COLUMNAS);
    }

    private record Resultado(String mensaje, List<ClientePMM> clientes) {
    }
}
