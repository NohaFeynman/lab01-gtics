package org.example.pupiletras.entity;

public class Letra {
    char letra;
    String palabra;
    int orden;


    public Letra(char letra, String palabra, int orden) {
        this.letra = letra;
        this.palabra = palabra;
        this.orden = orden;
    }

    public char getLetra() {
        return letra;
    }

    public void setLetra(char letra) {
        this.letra = letra;
    }

    public String getPalabra() {
        return palabra;
    }

    public void setPalabra(String palabra) {
        this.palabra = palabra;
    }

    public int getOrden() {
        return orden;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }
}
