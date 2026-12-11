package com.biblioteca.dto;

public class LibroRespuesta {

    private Long id;
    private String titulo;
    private String seccion;
    private int anioPublicacion;
    private String autor;
    private Double multaPorDia;
    private Double multaTotal;

    public LibroRespuesta(Long id, String titulo, String seccion,
                          int anioPublicacion, String autor,
                          Double multaPorDia, Double multaTotal) {
        this.id = id;
        this.titulo = titulo;
        this.seccion = seccion;
        this.anioPublicacion = anioPublicacion;
        this.autor = autor;
        this.multaPorDia = multaPorDia;
        this.multaTotal = multaTotal;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getSeccion() {
        return seccion;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public String getAutor() {
        return autor;
    }

    public Double getMultaPorDia() {
        return multaPorDia;
    }

    public Double getMultaTotal() {
        return multaTotal;
    }
}
