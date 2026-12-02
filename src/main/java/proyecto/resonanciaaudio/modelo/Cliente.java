package proyecto.resonanciaaudio.modelo;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente {
        private int idCliente;
        private String rut;
        private String nombreCompleto;
        private String telefono;
        private final List<Articulo> articulos;

        public Cliente() {
            this.articulos = new ArrayList<>();
        }

        public Cliente(int idCliente, String rut, String nombreCompleto, String telefono) {
            this.idCliente = idCliente;
            this.rut = rut;
            this.nombreCompleto = nombreCompleto;
            this.telefono = telefono;
            this.articulos = new ArrayList<>();
        }

        public Cliente(String rut, String nombreCompleto, String telefono) {
            this(0, rut, nombreCompleto, telefono);
        }

        public int getIdCliente() {
            return idCliente;
        }

        public void setIdCliente(int idCliente) {
            this.idCliente = idCliente;
        }

        public String getRut() {
            return rut;
        }

        public void setRut(String rut) {
            this.rut = rut;
        }

        public String getNombreCompleto() {
            return nombreCompleto;
        }

        public void setNombreCompleto(String nombreCompleto) {
            this.nombreCompleto = nombreCompleto;
        }

        public String getTelefono() {
            return telefono;
        }

        public void setTelefono(String telefono) {
            this.telefono = telefono;
        }

        public List<Articulo> getArticulos() {
            return Collections.unmodifiableList(articulos);
        }

        public void agregarArticulo(Articulo articulo) {
            if (articulo != null && !articulos.contains(articulo)) {
                articulos.add(articulo);
                articulo.setCliente(this);
            }
        }

        public void removerArticulo(Articulo articulo) {
            if (articulo != null) {
                articulos.remove(articulo);
            }
        }

        @Override
        public String toString() {
            return nombreCompleto + " (" + rut + ")";
        }
}
