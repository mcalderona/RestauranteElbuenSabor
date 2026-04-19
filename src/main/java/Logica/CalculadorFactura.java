package Logica;

import Servicios.Pedido;

public class CalculadorFactura {

    private static final double TASA_IVA              = 0.19;
    private static final double TASA_PROPINA          = 0.10;
    private static final double TASA_DESCUENTO        = 0.05;
    private static final double UMBRAL_PROPINA        = 50000;
    private static final int    MIN_ITEMS_DESCUENTO   = 3;

    private final Pedido pedido;

    public CalculadorFactura(Pedido pedido) {
        this.pedido = pedido;
    }

    public double calcularSubtotal() {
        return pedido.calcularSubtotal();
    }

    // El descuento del 5% aplica solo cuando el pedido tiene más de 3 productos distintos
    public double aplicarDescuento(double subtotal) {
        if (pedido.contarItemsDiferentes() > MIN_ITEMS_DESCUENTO) {
            return subtotal - (subtotal * TASA_DESCUENTO);
        }
        return subtotal;
    }

    public double calcularIVA(double base) {
        return base * TASA_IVA;
    }

    // La propina aplica sobre el total con IVA incluido, no sobre el subtotal
    public double calcularPropina(double totalConIva) {
        if (totalConIva > UMBRAL_PROPINA) {
            return totalConIva * TASA_PROPINA;
        }
        return 0;
    }

    public double calcularTotalFactura() {
        double subtotal           = calcularSubtotal();
        double subtotalDescuento  = aplicarDescuento(subtotal);
        double iva                = calcularIVA(subtotalDescuento);
        double totalConIva        = subtotalDescuento + iva;
        double propina            = calcularPropina(totalConIva);
        return totalConIva + propina;
    }
}
