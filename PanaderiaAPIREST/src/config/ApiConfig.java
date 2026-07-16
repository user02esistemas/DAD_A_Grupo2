package config;

/**
 * Configuracion central de la API REST. Lee variables de entorno reales y usa
 * valores locales por defecto para facilitar pruebas en desarrollo.
 */
public final class ApiConfig {

    public static final int API_PORT = getIntEnv("API_PORT", 8082);
    public static final String RMI_HOST = getEnv("RMI_HOST", "localhost");
    public static final int RMI_PORT = getIntEnv("RMI_PORT", 3240);
    public static final String JWT_SECRET = getEnv("JWT_SECRET", "Fn5QVtxoA1u4vElxZqiD");
    public static final long JWT_EXPIRATION_SECONDS = getLongEnv("JWT_EXPIRATION_SECONDS", 3600L);
    public static final String UPLOAD_DIRECTORY = getEnv("UPLOAD_DIRECTORY", "uploads");

    private ApiConfig() {
    }

    private static String getEnv(String nombre, String valorPorDefecto) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        return valor.trim();
    }

    private static int getIntEnv(String nombre, int valorPorDefecto) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            return valorPorDefecto;
        }
    }

    private static long getLongEnv(String nombre, long valorPorDefecto) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.trim().isEmpty()) {
            return valorPorDefecto;
        }
        try {
            return Long.parseLong(valor.trim());
        } catch (NumberFormatException ex) {
            return valorPorDefecto;
        }
    }
}
