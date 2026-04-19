package Logica;

import Servicios.Carta;
import Servicios.ItemPedido;
import Servicios.Pedido;
import Servicios.Producto;


public class FacturaImpresor {

    private static final String NOMBRE_RESTAURANTE  = "El Buen Sabor";
    private static final String DIRECCION           = "Calle 15 #8-32, Valledupar";
    private static final String NIT                 = "900.123.456-7";
    private static final String SEPARADOR_DOBLE     = "========================================";
    private static final String SEPARADOR_SIMPLE    = "----------------------------------------";


    public static void mostrarCarta() {
        imprimirEncabezado();
        System.out.println("    --- NUESTRA CARTA ---");
        System.out.println(SEPARADOR_DOBLE);

        Producto[] productos = Carta.getProductos();
        for (int indice = 0; indice < productos.length; indice++) {
            System.out.printf("%d. %-22s $%,.0f%n",
                    (indice + 1),
                    productos[indice].getNombre(),
                    productos[indice].getPrecio());
        }

        System.out.println(SEPARADOR_DOBLE);
    }



    public static void mostrarPedido(Pedido pedido) {
        System.out.println("--- PEDIDO ACTUAL ---");

        for (ItemPedido item : pedido.getItems()) {
            System.out.printf("%-20s x%-6d $%,.0f%n",
                    item.getProducto().getNombre(),
                    item.getCantidad(),
                    item.calcularSubtotal());
        }

        System.out.println("--------------------");
        System.out.printf("%-27s $%,.0f%n", "Subtotal:", pedido.calcularSubtotal());
    }



    public static void imprimirFacturaCompleta(Pedido pedido, int numeroFactura) {
        CalculadorFactura calculador = new CalculadorFactura(pedido);

        double subtotal          = calculador.calcularSubtotal();
        double subtotalDescuento = calculador.aplicarDescuento(subtotal);
        double iva               = calculador.calcularIVA(subtotalDescuento);
        double totalConIva       = subtotalDescuento + iva;
        double propina           = calculador.calcularPropina(totalConIva);
        double total             = totalConIva + propina;

        imprimirEncabezado();
        System.out.printf("FACTURA No. %03d%n", numeroFactura);
        System.out.println(SEPARADOR_SIMPLE);

        for (ItemPedido item : pedido.getItems()) {
            System.out.printf("%-20s x%-6d $%,.0f%n",
                    item.getProducto().getNombre(),
                    item.getCantidad(),
                    item.calcularSubtotal());
        }

        imprimirTotales(subtotalDescuento, iva, propina, total);
        imprimirPiePagina();
    }

    public static void imprimirFacturaResumen(Pedido pedido, int numeroFactura) {
        CalculadorFactura calculador = new CalculadorFactura(pedido);

        double subtotal          = calculador.calcularSubtotal();
        double subtotalDescuento = calculador.aplicarDescuento(subtotal);
        double iva               = calculador.calcularIVA(subtotalDescuento);
        double totalConIva       = subtotalDescuento + iva;
        double propina           = calculador.calcularPropina(totalConIva);
        double total             = totalConIva + propina;

        imprimirEncabezado();
        System.out.printf("FACTURA No. %03d (RESUMEN)%n", numeroFactura);
        System.out.println(SEPARADOR_SIMPLE);

        imprimirTotales(subtotalDescuento, iva, propina, total);
    }



    private static void imprimirEncabezado() {
        System.out.println(SEPARADOR_DOBLE);
        System.out.println("    RESTAURANTE " + NOMBRE_RESTAURANTE);
        System.out.println("    " + DIRECCION);
        System.out.println("    NIT: " + NIT);
        System.out.println(SEPARADOR_DOBLE);
    }

    private static void imprimirTotales(double subtotal, double iva, double propina, double total) {
        System.out.println(SEPARADOR_SIMPLE);
        System.out.printf("%-27s $%,.0f%n", "Subtotal:", subtotal);
        System.out.printf("%-27s $%,.0f%n", "IVA (19%):", iva);

        if (propina > 0) {
            System.out.printf("%-27s $%,.0f%n", "Propina (10%):", propina);
        }

        System.out.println(SEPARADOR_SIMPLE);
        System.out.printf("%-27s $%,.0f%n", "TOTAL:", total);
        System.out.println(SEPARADOR_DOBLE);
    }

    private static void imprimirPiePagina() {
        System.out.println("Gracias por su visita!");
        System.out.println(NOMBRE_RESTAURANTE + " - Valledupar");
        System.out.println(SEPARADOR_DOBLE);
    }
}
