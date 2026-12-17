package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

public enum CodigoPais {
    ECUADOR("593", 9),
    COLOMBIA("57", 10),
    PERU("51", 9),
    ARGENTINA("54", 10),
    MEXICO("52", 10);

    private final String prefijo;
    private final int longitudCelularSinCero; // Útil para validaciones opcionales

    CodigoPais(String prefijo, int longitudCelularSinCero) {
        this.prefijo = prefijo;
        this.longitudCelularSinCero = longitudCelularSinCero;
    }

    public String getPrefijo() {
        return prefijo;
    }

    /**
     * Toma el número ingresado por el usuario, elimina caracteres extraños,
     * remueve el cero inicial si existe, y concatena el prefijo internacional.
     */
    public String formatear(String numeroOriginal) {
        if (numeroOriginal == null) return "";

        // 1. Dejar solo números
        String limpio = numeroOriginal.replaceAll("[^0-9]", "");

        // 2. Si el usuario ya guardó el número con el prefijo incluido, no hacemos nada
        if (limpio.startsWith(this.prefijo)) {
            return limpio;
        }

        // 3. Quitar el cero inicial local si existe (ej: "0998685673" -> "998685673")
        if (limpio.startsWith("0")) {
            limpio = limpio.substring(1);
        }

        // 4. Retornar el prefijo + el número limpio
        return this.prefijo + limpio;
    }
}
