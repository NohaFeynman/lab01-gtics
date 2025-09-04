package org.example.pupiletras.entity;

import java.util.Objects;

public class Palabra {
    String palabra;
    int letrasCantidad;

    public Palabra(String palabra, int letrasCantidad) {
        this.palabra = palabra;
        this.letrasCantidad = letrasCantidad;
    }


    public String getPalabra() {
        return palabra;
    }

    public void setPalabra(String palabra) {
        this.palabra = palabra;
    }

    public int getLetrasCantidad() {
        return letrasCantidad;
    }

    public void setLetrasCantidad(int letrasCantidad) {
        this.letrasCantidad = letrasCantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Palabra palabra1 = (Palabra) o;
        return letrasCantidad == palabra1.letrasCantidad && Objects.equals(palabra, palabra1.palabra);
    }

    @Override
    public int hashCode() {
        return Objects.hash(palabra, letrasCantidad);
    }
}
