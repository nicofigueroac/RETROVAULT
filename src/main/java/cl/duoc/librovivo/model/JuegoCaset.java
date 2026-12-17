package cl.duoc.librovivo.model;

public class JuegoCaset extends ArticuloRetro {

    public static final String TIPO = "JuegoCaset";
    private static final double PRECIO_BASE = VALOR_MINIMO_JUEGO; // 20.000
    private static final double RECARGO_MAL_ESTADO = 0.20;

    private String autor;
    private boolean buenEstado;
    private double precioVenta;

    public JuegoCaset(String titulo, int anioPublicacion, int copiasDisponibles,
                      String autor, boolean buenEstado, boolean vendido) {
        this(titulo, anioPublicacion, copiasDisponibles, autor, buenEstado, vendido, PRECIO_BASE);
    }

    public JuegoCaset(String titulo, int anioPublicacion, int copiasDisponibles,
                      String autor, boolean buenEstado, boolean vendido, double precioVenta) {
        super(titulo, anioPublicacion, copiasDisponibles, vendido);
        setAutor(autor);
        this.buenEstado = buenEstado;
        setPrecioVenta(precioVenta);
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("El autor no puede estar vacío.");
        }
        this.autor = autor.trim();
    }

    public boolean isBuenEstado() {
        return buenEstado;
    }

    public void setBuenEstado(boolean buenEstado) {
        this.buenEstado = buenEstado;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        if (precioVenta < 0) {
            throw new IllegalArgumentException("El precio de venta no puede ser negativo.");
        }
        this.precioVenta = precioVenta;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioVenta() {
        double precio = Math.max(VALOR_MINIMO_JUEGO, precioVenta);
        if (!buenEstado) {
            precio += precio * RECARGO_MAL_ESTADO;
        }
        return Math.max(VALOR_MINIMO_JUEGO, precio);
    }
}