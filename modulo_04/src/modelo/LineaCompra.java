package modelo;


public class LineaCompra {
    public int idProducto;
    public int idCategoria;
    public String nombre;
    public int cantidad;
    public double precio;
    public double descuento;
    public LineaCompra(int producto, int categoria, String nombre, int cantidad, double precio) {
        this.idProducto = producto;
        this.idCategoria = categoria;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precio = precio;
    }
    public double importe() {
        return CalculoPromociones.redondear(cantidad * precio);
    }
    public double total() {
        return CalculoPromociones.redondear(importe() - descuento);
    }
}
