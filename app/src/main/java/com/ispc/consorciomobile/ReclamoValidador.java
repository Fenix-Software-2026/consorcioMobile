package com.ispc.consorciomobile;

public class ReclamoValidador {

        public static final int TITULO_MIN = 5, TITULO_MAX = 100;
        public static final int DESC_MIN = 20, DESC_MAX = 500;

        public static boolean tituloValido(String t) { return enRango(t, TITULO_MIN, TITULO_MAX); }
        public static boolean descripcionValida(String t) { return enRango(t, DESC_MIN, DESC_MAX); }

        private static boolean enRango(String t, int min, int max) {
            if (t == null) return false;
            int n = t.trim().length();
            return n >= min && n <= max;
        }
    }
