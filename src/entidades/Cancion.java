package entidades;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Cancion {

    @JsonProperty("Titulo")
    private String titulo;

    @JsonProperty("Duracion")
    private String duracion;

    @JsonProperty("Año")
    private String anio;

    @JsonProperty("Genero")
    private String genero;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }

    public String getAnio() { return anio; }
    public void setAnio(String anio) { this.anio = anio; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    @Override
    public String toString() {
        return titulo;
    }
}
