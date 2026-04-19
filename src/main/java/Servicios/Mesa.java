package Servicios;


public class Mesa {

    private int numeroMesa;
    private boolean activa;
    private final Pedido pedido;

    public Mesa() {
        this.numeroMesa = 0;
        this.activa = false;
        this.pedido = new Pedido();
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        this.numeroMesa = numeroMesa;
    }

    public boolean estaActiva() {
        return activa;
    }

    public void activar() {
        this.activa = true;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void reiniciar() {
        this.numeroMesa = 0;
        this.activa = false;
        this.pedido.limpiar();
    }
}
