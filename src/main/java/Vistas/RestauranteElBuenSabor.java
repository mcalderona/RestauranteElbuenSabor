package Vistas;

import Dao.GestorArchivos;
import Logica.CalculadorFactura;
import Logica.FacturaImpresor;
import Servicios.Carta;
import Servicios.Mesa;
import Servicios.Producto;

import java.util.Scanner;

public class RestauranteElBuenSabor {

    private static final int OPCION_VER_CARTA = 1;
    private static final int OPCION_AGREGAR = 2;
    private static final int OPCION_VER_PEDIDO = 3;
    private static final int OPCION_FACTURA = 4;
    private static final int OPCION_NUEVA_MESA = 5;
    private static final int OPCION_SALIR = 0;
    private static final int MESA_POR_DEFECTO = 1;
    private static final int MAX_INTENTOS_INVALIDOS = 3;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Mesa mesa = new Mesa();
        GestorArchivos gestor = new GestorArchivos();

        int numeroFactura = 1;
        int intentosInvalidos = 0;
        boolean ejecutando = true;

        while (ejecutando) {
            System.out.println("RESTAURANTE EL BUEN SABOR");
            mostrarMenu();
            int opcionMenu = scanner.nextInt();

            if (opcionMenu == OPCION_VER_CARTA) {
                FacturaImpresor.mostrarCarta();
                System.out.println();

            } else if (opcionMenu == OPCION_AGREGAR) {
                agregarProducto(scanner, mesa);
                System.out.println();

            } else if (opcionMenu == OPCION_VER_PEDIDO) {
                System.out.println();
                if (hayProductosEnPedido(mesa)) {
                    FacturaImpresor.mostrarPedido(mesa.getPedido());
                } else {
                    System.out.println("No hay productos en el pedido actual.");
                    System.out.println("Use la opcion 2 para agregar productos.");
                }
                System.out.println();

            } else if (opcionMenu == OPCION_FACTURA) {
                System.out.println();

                if (hayProductosEnPedido(mesa)) {
                    FacturaImpresor.imprimirFacturaCompleta(mesa.getPedido(), numeroFactura);

                    CalculadorFactura calculador = new CalculadorFactura(mesa.getPedido());
                    double subtotal = calculador.calcularSubtotal();
                    double subtotalConDescuento = calculador.aplicarDescuento(subtotal);
                    double iva = calculador.calcularIVA(subtotalConDescuento);
                    double totalConIva = subtotalConDescuento + iva;
                    double propina = calculador.calcularPropina(totalConIva);
                    double total = totalConIva + propina;

                    boolean facturaGuardada = gestor.guardarFactura(
                            numeroFactura,
                            mesa.getNumeroMesa(),
                            mesa.getPedido(),
                            subtotalConDescuento,
                            iva,
                            propina,
                            total
                    );

                    boolean pedidoGuardado = gestor.guardarPedidoCSV(
                            mesa.getNumeroMesa(),
                            mesa.getPedido()
                    );

                    if (facturaGuardada) {
                        System.out.println("Factura guardada correctamente.");
                    } else {
                        System.out.println("No se pudo guardar la factura.");
                    }

                    if (pedidoGuardado) {
                        System.out.println("Pedido guardado correctamente.");
                    } else {
                        System.out.println("No se pudo guardar el pedido.");
                    }

                    numeroFactura = numeroFactura + 1;
                    mesa.reiniciar();
                    System.out.println();

                } else {
                    System.out.println("No se puede generar factura.");
                    System.out.println("No hay productos en el pedido.");
                    System.out.println("Use la opcion 2 para agregar productos primero.");
                }

            } else if (opcionMenu == OPCION_NUEVA_MESA) {
                System.out.println();
                mesa.reiniciar();
                System.out.println("Mesa reiniciada. Lista para nuevo cliente.");
                System.out.println();

            } else if (opcionMenu == OPCION_SALIR) {
                ejecutando = false;
                System.out.println("Hasta luego");

            } else {
                System.out.println("Opcion no valida. Seleccione entre 0 y 5.");
                intentosInvalidos = intentosInvalidos + 1;

                if (intentosInvalidos >= MAX_INTENTOS_INVALIDOS) {
                    System.out.println("Demasiados intentos invalidos.");
                    intentosInvalidos = 0;
                }
            }
        }

        scanner.close();
    }

    private static void mostrarMenu() {
        System.out.println("1. Ver carta");
        System.out.println("2. Agregar producto al pedido");
        System.out.println("3. Ver pedido actual");
        System.out.println("4. Generar factura");
        System.out.println("5. Nueva mesa");
        System.out.println("0. Salir");
        System.out.println("========================================");
        System.out.print("Seleccione una opcion: ");
    }

    private static void agregarProducto(Scanner scanner, Mesa mesa) {
        System.out.println("--- AGREGAR PRODUCTO ---");
        System.out.print("Numero de producto (1-" + Carta.getTotalProductos() + "): ");
        int numeroProducto = scanner.nextInt();

        System.out.print("Cantidad: ");
        int cantidad = scanner.nextInt();

        if (numeroProducto <= 0 || numeroProducto > Carta.getTotalProductos()) {
            if (numeroProducto <= 0) {
                System.out.println("El numero debe ser mayor a cero.");
            } else {
                System.out.println("Producto no existe. La carta tiene " + Carta.getTotalProductos() + " productos.");
            }
            return;
        }

        if (cantidad <= 0) {
            if (cantidad == 0) {
                System.out.println("La cantidad no puede ser cero.");
            } else {
                System.out.println("Cantidad invalida. Ingrese un valor positivo.");
            }
            return;
        }

        if (!mesa.estaActiva()) {
            System.out.print("Ingrese numero de mesa: ");
            int numeroMesa = scanner.nextInt();

            if (numeroMesa > 0) {
                mesa.setNumeroMesa(numeroMesa);
            } else {
                mesa.setNumeroMesa(MESA_POR_DEFECTO);
            }

            mesa.activar();
        }

        Producto producto = Carta.getProducto(numeroProducto - 1);
        mesa.getPedido().agregarItem(producto, cantidad);

        System.out.println("Producto agregado al pedido.");
        System.out.println("  -> " + producto.getNombre() + " x" + cantidad);
    }

    private static boolean hayProductosEnPedido(Mesa mesa) {
        return mesa.getPedido().tieneProductos();
    }
}