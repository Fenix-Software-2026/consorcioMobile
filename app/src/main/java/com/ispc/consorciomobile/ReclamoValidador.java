package com.ispc.consorciomobile;

public class ReclamoValidador {

    public static final int MIN_CARACTERES = 20;
    public static final int MAX_CARACTERES = 500;
    // Valida que el texto no sea nulo, no quede vacío tras trim() y esté dentro del rango permitido
        public static boolean esValido(String texto) {
            if (texto == null) {
                return false;
            }
            String textoTrimmed = texto.trim();
            int longitud = textoTrimmed.length();
            return !textoTrimmed.isEmpty() && longitud >= MIN_CARACTERES && longitud <= MAX_CARACTERES;        }
    }
