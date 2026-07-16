package config;

/**
 * Centraliza la configuracion del servidor RMI y de la base de datos.
 *
 * No se usa archivo .env porque este proyecto Java SE no tiene una libreria
 * dotenv. En su lugar se leen variables de entorno reales del sistema y, si no
 * existen, se aplican valores locales por defecto para facilitar el arranque
 * academico del proyecto.
 */
public final class ServidorConfig {

    public static final int RMI_PORT = getIntEnv("RMI_PORT", 3240);

    public static final String DB_HOST = getEnv("DB_HOST", "localhost");
    public static final String DB_INSTANCE = getEnv("DB_INSTANCE", "MSSQLSERVER");
    public static final String DB_NAME = getEnv("DB_NAME", "DonAndresAPP");
    public static final String DB_USER = getEnv("DB_USER", "sa");
    public static final String DB_PASSWORD = getEnv("DB_PASSWORD", "dba");

    public static final String RMI_CATALOGO_SERVICE = "catalogoService";
    public static final String RMI_CAJA_SERVICE = "cajaService";
    public static final String RMI_PRODUCTO_SERVICE = "productoService";
    public static final String RMI_PERSONA_SERVICE = "personaService";
    public static final String RMI_VENTA_SERVICE = "ventaService";
    public static final String RMI_SEGURIDAD_SERVICE = "seguridadService";
    public static final String RMI_REPORTE_SERVICE = "reporteService";

    private ServidorConfig() {
    }

    /** Construye la URL JDBC compatible con sqljdbc4.jar y SQL Server Express. */
    public static String getJdbcUrl() {
        return "jdbc:sqlserver://" + DB_HOST + "\\" + DB_INSTANCE
                + ";databaseName=" + DB_NAME;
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
}
