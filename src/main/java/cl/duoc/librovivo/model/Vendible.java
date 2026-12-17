package cl.duoc.librovivo.model;

/**
 * Comportamiento asociado a artículos retro que pueden venderse.
 */
public interface Vendible {

    boolean isVendido();

    void setVendido(boolean vendido);

    double vender(int cantidad);
}