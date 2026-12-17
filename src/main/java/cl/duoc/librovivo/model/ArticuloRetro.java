package cl.duoc.librovivo.model;

public abstract class ArticuloRetro {

    public static final double VALOR_MINIMO_JUEGO = 20000.0;

    private int id;
    private String titulo;
    private int anioPublicacion;
    private int copiasDisponibles;
    private boolean vendido;

    protected ArticuloRetro(String titulo, int anioPublicacion, int copiasDisponibles) {
        this(titulo, anioPublicacion, copiasDisponibles, false);
    }

    protected ArticuloRetro(String titulo, int anioPublicacion, int copiasDisponibles, boolean vendido) {
        setTitulo(titulo);
        setAnioPublicacion(anioPublicacion);
        setCopiasDisponibles(copiasDisponibles);
        this.vendido = vendido;
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("El ID no puede ser negativo.");
        this.id = id;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("El título no puede estar vacío.");
        this.titulo = titulo.trim();
    }

    public int getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(int anioPublicacion) {
        if (anioPublicacion < 1970 || anioPublicacion > 2026) {
            throw new IllegalArgumentException("Año fuera de rango.");
        }
        this.anioPublicacion = anioPublicacion;
    }

    public int getCopiasDisponibles() { return copiasDisponibles; }
    public void setCopiasDisponibles(int copiasDisponibles) {
        if (copiasDisponibles < 0) throw new IllegalArgumentException("Las copias no pueden ser negativas.");
        this.copiasDisponibles = copiasDisponibles;
    }

    public boolean isVendido() { return vendido; }
    public void setVendido(boolean vendido) { this.vendido = vendido; }

    /**
     * Valida que no esté vendido y que haya copias suficientes,
     * calcula el total aplicando el mínimo de $20.000 y actualiza el stock.
     */
    public double vender(int cantidad) {
        if (vendido) {
            throw new IllegalStateException("El juego \"" + titulo + "\" ya figura como vendido.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }
        if (copiasDisponibles < cantidad) {
            throw new IllegalStateException("No hay suficientes copias disponibles para la venta.");
        }

        double precioUnitario = Math.max(VALOR_MINIMO_JUEGO, calcularPrecioVenta());
        double totalCobrar = Math.max(VALOR_MINIMO_JUEGO, precioUnitario * cantidad);

        this.copiasDisponibles -= cantidad;
        if (this.copiasDisponibles == 0) {
            this.vendido = true;
        }
        return totalCobrar;
    }

    public abstract String getTipo();
    public abstract double calcularPrecioVenta();
}