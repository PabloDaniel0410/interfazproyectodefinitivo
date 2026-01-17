package com.example.interfazproyecto1;

public class Libro {

    private int idlibro;
    private String nombre;
    private String editorial;
    private String isbn;
    private String autor;

    public Libro(int idlibro, String nombre, String editorial, String isbn) {
        this(idlibro, nombre, editorial, isbn, "");
    }

    public Libro(int idlibro, String nombre, String editorial, String isbn, String autor) {
        this.idlibro = idlibro;
        this.nombre = nombre;
        this.editorial = editorial;
        this.isbn = isbn;
        this.autor = autor;
    }

    public int getIdlibro() {
        return idlibro;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEditorial() {
        return editorial;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getAutor() {
        return autor;
    }

    public void setIdlibro(int idlibro) {
        this.idlibro = idlibro;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    @Override
    public String toString() {
        return nombre + " - " + editorial;
    }
}