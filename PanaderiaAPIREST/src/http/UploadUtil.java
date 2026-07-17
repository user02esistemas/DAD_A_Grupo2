package http;

import com.sun.net.httpserver.HttpExchange;
import config.ApiConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.UUID;

/** Guarda y publica imagenes de productos desde la API REST. */
public final class UploadUtil {

    private static final Path ROOT = Paths.get(ApiConfig.UPLOAD_DIRECTORY).toAbsolutePath().normalize();
    private static final int MAX_IMAGE_BYTES = 2 * 1024 * 1024;

    private UploadUtil() {
    }

    public static String guardarImagenProducto(int productoId, String dataUrl) throws IOException {
        return guardarImagen("productos", productoId, dataUrl);
    }

    public static String guardarImagenUsuario(int usuarioId, String dataUrl) throws IOException {
        return guardarImagen("usuarios", usuarioId, dataUrl);
    }

    private static String guardarImagen(String tipo, int id, String dataUrl) throws IOException {
        if (dataUrl == null || !dataUrl.startsWith("data:image/")) {
            throw new IllegalArgumentException("Debe enviar una imagen valida.");
        }

        int separator = dataUrl.indexOf(",");
        if (separator < 0 || !dataUrl.substring(0, separator).contains(";base64")) {
            throw new IllegalArgumentException("El formato de imagen no es valido.");
        }

        String extension = extension(dataUrl.substring(0, separator));
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(dataUrl.substring(separator + 1));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("No se pudo leer la imagen seleccionada.");
        }

        if (bytes.length == 0 || bytes.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("La imagen debe tener un tamano maximo de 2 MB.");
        }

        Path directory = ROOT.resolve(tipo);
        Files.createDirectories(directory);
        String filename = id + "-" + UUID.randomUUID().toString() + extension;
        Files.write(directory.resolve(filename), bytes, StandardOpenOption.CREATE_NEW);
        return "/uploads/" + tipo + "/" + filename;
    }

    public static void eliminarImagenLocal(String foto) throws IOException {
        if (foto == null || !foto.startsWith("/uploads/")) {
            return;
        }
        Path file = ROOT.resolve(foto.substring("/uploads/".length())).normalize();
        if (file.startsWith(ROOT)) {
            Files.deleteIfExists(file);
        }
    }

    public static void servir(HttpExchange exchange, String path) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ResponseUtil.error(exchange, 405, "Metodo no permitido.");
            return;
        }
        if (!path.startsWith("/uploads/")) {
            ResponseUtil.error(exchange, 404, "Archivo no encontrado.");
            return;
        }

        Path file = ROOT.resolve(path.substring("/uploads/".length())).normalize();
        if (!file.startsWith(ROOT) || !Files.isRegularFile(file)) {
            ResponseUtil.error(exchange, 404, "Archivo no encontrado.");
            return;
        }

        byte[] bytes = Files.readAllBytes(file);
        String contentType = Files.probeContentType(file);
        CorsUtil.apply(exchange);
        exchange.getResponseHeaders().set("Content-Type", contentType == null ? "application/octet-stream" : contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String extension(String header) {
        if (header.startsWith("data:image/png")) {
            return ".png";
        }
        if (header.startsWith("data:image/webp")) {
            return ".webp";
        }
        if (header.startsWith("data:image/gif")) {
            return ".gif";
        }
        if (header.startsWith("data:image/jpeg") || header.startsWith("data:image/jpg")) {
            return ".jpg";
        }
        throw new IllegalArgumentException("Solo se permiten imagenes JPG, PNG, WEBP o GIF.");
    }
}
