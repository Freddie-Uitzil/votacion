package mx.uady.ciudadanovota.model;

import java.util.Arrays;
import java.util.Optional;

public enum TiposDeProyecto {
    PARQUE("Parque"),
    ESPACIO_PUBLICO("Espacio Público");

    private String descripcion;

    private TiposDeProyecto(String desc) {
        this.descripcion = desc;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    /**
     * Convierte un String a TipoProyecto
     * @param texto el tipo como texto
     * @return TipoProyecto correspondiente
     * @throws IllegalArgumentException si el tipo no es válido
     */
    public static TiposDeProyecto fromString(String texto) {
        validarTextoNoNulo(texto);
        String textoNormalizado = normalizarTexto(texto);
        return buscarTipoPorTexto(textoNormalizado);
    }

    private static void validarTextoNoNulo(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("El tipo de proyecto no puede ser null");
        }
    }

    private static String normalizarTexto(String texto) {
        return texto.trim()
                .toUpperCase()
                .replace(" ", "_")
                .replace("-", "_");
    }

    private static TiposDeProyecto buscarTipoPorTexto(String textoNormalizado) {
        Optional<TiposDeProyecto> resultado = Arrays.stream(TiposDeProyecto.values())
                .filter(tipo -> tipo.name().equals(textoNormalizado))
                .findFirst();

        return resultado.orElseThrow(() ->
                crearExcepcionTipoInvalido(textoNormalizado)
        );
    }

    private static IllegalArgumentException crearExcepcionTipoInvalido(String textoInvalido) {
        String tiposValidos = obtenerTiposValidos();
        String mensaje = String.format(
                "Tipo de proyecto inválido: %s. Tipos válidos: %s",
                textoInvalido,
                tiposValidos
        );
        return new IllegalArgumentException(mensaje);
    }

    private static String obtenerTiposValidos() {
        return Arrays.stream(TiposDeProyecto.values())
                .map(Enum::name)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }

    /**
     * Verifica si el texto corresponde a un tipo válido
     * @param texto el texto a verificar
     * @return true si es válido, false en caso contrario
     */
    public static boolean esValido(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }

        try {
            fromString(texto);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Obtiene todos los tipos disponibles como array de Strings
     * @return array con los nombres de los tipos
     */
    public static String[] obtenerTodosLosNombres() {
        return Arrays.stream(values())
                .map(Enum::name)
                .toArray(String[]::new);
    }

    @Override
    public String toString() {
        return this.descripcion;
    }
}