package http;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * Utilidad JSON minima para evitar dependencias externas. Serializa DTOs Java,
 * listas, mapas y tipos simples suficientes para la base de la API.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String toJson(Object value) {
        return toJson(value, new IdentityHashMap<Object, Boolean>());
    }

    public static String getStringField(String json, String fieldName) {
        if (json == null || fieldName == null) {
            return null;
        }
        String key = "\"" + fieldName + "\"";
        int keyIndex = json.indexOf(key);
        if (keyIndex < 0) {
            return null;
        }
        int colonIndex = json.indexOf(':', keyIndex + key.length());
        if (colonIndex < 0) {
            return null;
        }
        int valueStart = colonIndex + 1;
        while (valueStart < json.length() && Character.isWhitespace(json.charAt(valueStart))) {
            valueStart++;
        }
        if (json.startsWith("null", valueStart)) {
            return null;
        }
        if (valueStart >= json.length() || json.charAt(valueStart) != '"') {
            return null;
        }

        StringBuilder result = new StringBuilder();
        boolean escape = false;
        for (int i = valueStart + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escape) {
                result.append(c);
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                return result.toString();
            } else {
                result.append(c);
            }
        }
        return null;
    }

    public static Integer getIntegerField(String json, String fieldName) {
        String value = getRawField(json, fieldName);
        if (value == null || "null".equalsIgnoreCase(value)) {
            return null;
        }
        return Integer.valueOf(value);
    }

    public static BigDecimal getBigDecimalField(String json, String fieldName) {
        String value = getRawField(json, fieldName);
        if (value == null || "null".equalsIgnoreCase(value)) {
            return null;
        }
        return new BigDecimal(value);
    }

    /** Obtiene un arreglo JSON de enteros; devuelve null cuando el campo no existe. */
    public static List<Integer> getIntegerArrayField(String json, String fieldName) {
        if (json == null || fieldName == null) {
            return null;
        }
        String key = "\"" + fieldName + "\"";
        int keyIndex = json.indexOf(key);
        if (keyIndex < 0) {
            return null;
        }
        int colonIndex = json.indexOf(':', keyIndex + key.length());
        if (colonIndex < 0) {
            throw new IllegalArgumentException("El arreglo " + fieldName + " no es válido.");
        }
        int start = colonIndex + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        if (start >= json.length() || json.charAt(start) != '[') {
            throw new IllegalArgumentException("El campo " + fieldName + " debe ser un arreglo de enteros.");
        }
        int end = json.indexOf(']', start + 1);
        if (end < 0) {
            throw new IllegalArgumentException("El arreglo " + fieldName + " no está cerrado.");
        }
        String values = json.substring(start + 1, end).trim();
        List<Integer> result = new ArrayList<Integer>();
        if (values.length() == 0) {
            return result;
        }
        String[] parts = values.split(",");
        for (String part : parts) {
            try {
                int value = Integer.parseInt(part.trim());
                if (value <= 0) {
                    throw new NumberFormatException();
                }
                result.add(Integer.valueOf(value));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("El campo " + fieldName + " debe contener identificadores válidos.");
            }
        }
        return result;
    }

    private static String getRawField(String json, String fieldName) {
        if (json == null || fieldName == null) {
            return null;
        }
        String key = "\"" + fieldName + "\"";
        int keyIndex = json.indexOf(key);
        if (keyIndex < 0) {
            return null;
        }
        int colonIndex = json.indexOf(':', keyIndex + key.length());
        if (colonIndex < 0) {
            return null;
        }
        int start = colonIndex + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == ',' || c == '}' || Character.isWhitespace(c)) {
                break;
            }
            end++;
        }
        if (end <= start) {
            return null;
        }
        return json.substring(start, end).trim();
    }

    private static String toJson(Object value, IdentityHashMap<Object, Boolean> visited) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String || value instanceof Character) {
            return quote(String.valueOf(value));
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof Date) {
            return quote(formatDate((Date) value));
        }
        if (value instanceof Collection) {
            return collectionToJson((Collection<?>) value, visited);
        }
        if (value instanceof Map) {
            return mapToJson((Map<?, ?>) value, visited);
        }
        if (value.getClass().isArray()) {
            return arrayToJson(value, visited);
        }
        if (visited.containsKey(value)) {
            return "null";
        }
        visited.put(value, Boolean.TRUE);
        return beanToJson(value, visited);
    }

    private static String beanToJson(Object bean, IdentityHashMap<Object, Boolean> visited) {
        StringBuilder json = new StringBuilder("{");
        Method[] methods = bean.getClass().getMethods();
        boolean first = true;
        for (Method method : methods) {
            if (method.getParameterTypes().length != 0 || method.getDeclaringClass() == Object.class) {
                continue;
            }
            String property = propertyName(method.getName());
            if (property == null || "class".equals(property) || "passwordHash".equals(property)) {
                continue;
            }
            try {
                Object value = method.invoke(bean);
                if (!first) {
                    json.append(',');
                }
                json.append(quote(property)).append(':').append(toJson(value, visited));
                first = false;
            } catch (Exception ex) {
                // Si un getter falla, se omite para no romper toda la respuesta.
            }
        }
        json.append('}');
        visited.remove(bean);
        return json.toString();
    }

    private static String propertyName(String methodName) {
        if (methodName.startsWith("get") && methodName.length() > 3) {
            return Character.toLowerCase(methodName.charAt(3)) + methodName.substring(4);
        }
        if (methodName.startsWith("is") && methodName.length() > 2) {
            return Character.toLowerCase(methodName.charAt(2)) + methodName.substring(3);
        }
        return null;
    }

    private static String collectionToJson(Collection<?> collection, IdentityHashMap<Object, Boolean> visited) {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (Object item : collection) {
            if (!first) {
                json.append(',');
            }
            json.append(toJson(item, visited));
            first = false;
        }
        json.append(']');
        return json.toString();
    }

    private static String mapToJson(Map<?, ?> map, IdentityHashMap<Object, Boolean> visited) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                json.append(',');
            }
            json.append(quote(String.valueOf(entry.getKey()))).append(':').append(toJson(entry.getValue(), visited));
            first = false;
        }
        json.append('}');
        return json.toString();
    }

    private static String arrayToJson(Object array, IdentityHashMap<Object, Boolean> visited) {
        StringBuilder json = new StringBuilder("[");
        int length = Array.getLength(array);
        for (int i = 0; i < length; i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(toJson(Array.get(array, i), visited));
        }
        json.append(']');
        return json.toString();
    }

    private static String quote(String text) {
        StringBuilder result = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':
                    result.append("\\\"");
                    break;
                case '\\':
                    result.append("\\\\");
                    break;
                case '\n':
                    result.append("\\n");
                    break;
                case '\r':
                    result.append("\\r");
                    break;
                case '\t':
                    result.append("\\t");
                    break;
                default:
                    result.append(c);
            }
        }
        result.append('"');
        return result.toString();
    }

    private static String formatDate(Date date) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(date);
    }
}
