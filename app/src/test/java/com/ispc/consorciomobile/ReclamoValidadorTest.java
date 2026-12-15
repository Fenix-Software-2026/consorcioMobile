package com.ispc.consorciomobile;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReclamoValidadorTest {

    @Test
    public void validarTextoReclamo_valorValido_retornaTrue() {
        // // Arrange
        String texto = "Rotura de luces en palier";

        // // Act
        boolean resultado = ReclamoValidador.descripcionValida(texto);

        // // Assert
        assertTrue(resultado);
    }

    @Test
    public void validarTextoReclamo_valorVacio_retornaFalse() {
        // // Arrange
        String texto = "";

        // // Act
        boolean resultado = ReclamoValidador.descripcionValida(texto);

        // // Assert
        assertFalse(resultado);
    }

    @Test
    public void validarTextoReclamo_soloEspacios_retornaFalse() {
        // Arrange
        String texto = "    ";

        // Act
        boolean resultado = ReclamoValidador.descripcionValida(texto);

        // Assert
        assertFalse(resultado);
    }

    private static String x(int n) {
        return new String(new char[n]).replace('\0', 'a');
    }

    @Test
    public void descripcion_19caracteres_retornaFalse() {
        // Arrange
        String descripcion = x(19);

        // Act
        boolean resultado = ReclamoValidador.descripcionValida(descripcion);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void descripcion_20caracteres_retornaTrue() {
        // Arrange
        String descripcion = x(20);

        // Act
        boolean resultado = ReclamoValidador.descripcionValida(descripcion);

        // Assert
        assertTrue(resultado);
    }

    @Test
    public void descripcion_500caracteres_retornaTrue() {
        // Arrange
        String descripcion = x(500);

        // Act
        boolean resultado = ReclamoValidador.descripcionValida(descripcion);

        // Assert
        assertTrue(resultado);
    }

    @Test
    public void descripcion_501caracteres_retornaFalse() {
        // Arrange
        String descripcion = x(501);

        // Act
        boolean resultado = ReclamoValidador.descripcionValida(descripcion);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void titulo_4caracteres_retornaFalse() {
        // Arrange
        String titulo = x(4);

        // Act
        boolean resultado = ReclamoValidador.tituloValido(titulo);

        // Assert
        assertFalse(resultado);
    }

    @Test
    public void titulo_5caracteres_retornaTrue() {
        // Arrange
        String titulo = x(5);

        // Act
        boolean resultado = ReclamoValidador.tituloValido(titulo);

        // Assert
        assertTrue(resultado);
    }

    @Test
    public void texto_null_retornaFalse() {
        // Arrange
        String titulo = null;

        // Act
        boolean resultado = ReclamoValidador.tituloValido(titulo);

        // Assert
        assertFalse(resultado);
    }

}