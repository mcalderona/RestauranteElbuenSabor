package Dao;

import Servicios.ItemPedido;
import Servicios.Pedido;
import Servicios.Producto;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class GestorArchivos {

    private final String directorioBase;
    private final String directorioFacturas;
    private final String directorioPedidos;

    private static final String EXTENSION_TXT = ".txt";
    private static final String EXTENSION_CSV = ".csv";

    public GestorArchivos() {
        this.directorioBase = new File("").getAbsolutePath() + File.separator;
        this.directorioFacturas = directorioBase + "facturas" + File.separator;
        this.directorioPedidos = directorioBase + "pedidos" + File.separator;

        crearDirectorios();

    }

    private void mostrarUbicacionArchivos() {
        System.out.println("========================================");
        System.out.println("UBICACION BASE DE ARCHIVOS:");
        System.out.println(directorioBase);
        System.out.println("FACTURAS: " + directorioFacturas);
        System.out.println("PEDIDOS: " + directorioPedidos);
        System.out.println("========================================");
        System.out.println();
    }

    private void crearDirectorios() {
        File dirFacturas = new File(directorioFacturas);
        File dirPedidos = new File(directorioPedidos);

        if (!dirFacturas.exists()) {
            dirFacturas.mkdirs();
        }
        if (!dirPedidos.exists()) {
            dirPedidos.mkdirs();
        }
    }

    public boolean guardarFactura(int numeroFactura, int numeroMesa, Pedido pedido,
                                  double subtotal, double iva, double propina, double total) {

        String nombreArchivo = directorioFacturas + "factura_" +
                String.format("%03d", numeroFactura) + EXTENSION_TXT;

        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo))) {

            SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            String fechaHora = formatoFecha.format(new Date());

            writer.println("========================================");
            writer.println("    RESTAURANTE EL BUEN SABOR");
            writer.println("    Calle 15 #8-32, Valledupar");
            writer.println("    NIT: 900.123.456-7");
            writer.println("========================================");
            writer.println("FACTURA No. " + String.format("%03d", numeroFactura));
            writer.println("Mesa: " + numeroMesa);
            writer.println("Fecha: " + fechaHora);
            writer.println("----------------------------------------");
            writer.println();

            for (ItemPedido item : pedido.getItems()) {
                writer.printf("%-20s x%-6d $%,.0f%n",
                        item.getProducto().getNombre(),
                        item.getCantidad(),
                        item.calcularSubtotal());
            }

            writer.println("----------------------------------------");
            writer.printf("%-27s $%,.0f%n", "Subtotal:", subtotal);
            writer.printf("%-27s $%,.0f%n", "IVA (19%):", iva);

            if (propina > 0) {
                writer.printf("%-27s $%,.0f%n", "Propina (10%):", propina);
            }

            writer.println("----------------------------------------");
            writer.printf("%-27s $%,.0f%n", "TOTAL:", total);
            writer.println("========================================");
            writer.println("Gracias por su visita!");
            writer.println("El Buen Sabor - Valledupar");
            writer.println("========================================");

            return true;

        } catch (IOException e) {
            System.err.println("Error al guardar factura: " + e.getMessage());
            return false;
        }
    }

    public boolean guardarPedidoCSV(int numeroMesa, Pedido pedido) {
        SimpleDateFormat formatoArchivo = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String fechaHora = formatoArchivo.format(new Date());

        String nombreArchivo = directorioPedidos + "pedido_mesa" + numeroMesa +
                "_" + fechaHora + EXTENSION_CSV;

        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo))) {

            writer.println("Producto,Cantidad,PrecioUnitario,Subtotal");

            for (ItemPedido item : pedido.getItems()) {
                writer.printf("%s,%d,%.2f,%.2f%n",
                        item.getProducto().getNombre(),
                        item.getCantidad(),
                        item.getProducto().getPrecio(),
                        item.calcularSubtotal());
            }

            return true;

        } catch (IOException e) {
            System.err.println("Error al guardar pedido CSV: " + e.getMessage());
            return false;
        }
    }

    public Pedido cargarPedidoCSV(String nombreArchivo) {
        Pedido pedido = new Pedido();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(directorioPedidos + nombreArchivo))) {

            reader.readLine();

            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] datos = linea.split(",");

                if (datos.length >= 3) {
                    String nombreProducto = datos[0];
                    int cantidad = Integer.parseInt(datos[1]);
                    double precio = Double.parseDouble(datos[2]);

                    Producto producto = new Producto(nombreProducto, precio);
                    pedido.agregarItem(producto, cantidad);
                }
            }

            return pedido;

        } catch (IOException | NumberFormatException e) {
            System.err.println("Error al cargar pedido: " + e.getMessage());
            return null;
        }
    }

    public List<String> listarArchivos(String tipoArchivo) {
        List<String> archivos = new ArrayList<>();
        String directorio;

        switch (tipoArchivo.toLowerCase()) {
            case "facturas":
                directorio = directorioFacturas;
                break;
            case "pedidos":
                directorio = directorioPedidos;
                break;
            default:
                return archivos;
        }

        File dir = new File(directorio);
        File[] files = dir.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    archivos.add(file.getName());
                }
            }
        }

        return archivos;
    }
}