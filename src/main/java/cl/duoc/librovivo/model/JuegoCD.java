package cl.duoc.librovivo.model;

public class JuegoCD extends ArticuloRetro {

    public static final String TIPO = "CD";
    private static final double PRECIO_BASE = 15000.0;
    private static final double RECARGO_TAMANO = 0.15;
    private static final double UMBRAL_GB = 4.7;

    private double pesoGb;
    private double precioVenta;

    public JuegoCD(String titulo, int anioPublicacion, int copiasDisponibles, double pesoGb) {
        this(titulo, anioPublicacion, copiasDisponibles, pesoGb, false, VALOR_MINIMO_JUEGO);
    }

    public JuegoCD(String titulo, int anioPublicacion, int copiasDisponibles,
                   double pesoGb, boolean vendido, double precioVenta) {
        super(titulo, anioPublicacion, copiasDisponibles, vendido);
        setPesoGb(pesoGb);
        setPrecioVenta(precioVenta);
    }

    public double getPesoGb() { return pesoGb; }

    public void setPesoGb(double pesoGb) {
        if (pesoGb <= 0) throw new IllegalArgumentException("El peso en GB debe ser mayor que cero.");
        this.pesoGb = pesoGb;
    }

    public double getPrecioVenta() { return precioVenta; }

    public void setPrecioVenta(double precioVenta) {
        if (precioVenta < 0) throw new IllegalArgumentException("El precio de venta no puede ser negativo.");
        this.precioVenta = precioVenta;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public double calcularPrecioVenta() {
        double precio = Math.max(PRECIO_BASE, precioVenta);
        if (pesoGb > UMBRAL_GB) {
            precio += precio * RECARGO_TAMANO;
        }
        return Math.max(VALOR_MINIMO_JUEGO, precio);
    }
}