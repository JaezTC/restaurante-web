package pe.restaurante.web;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Serializador JSON mínimo para las respuestas de la API (evita dependencias externas). */
final class Json {

    private Json() {
    }

    static String escribir(Object valor) {
        if (valor == null) {
            return "null";
        }
        if (valor instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (valor instanceof Number || valor instanceof Boolean) {
            return valor.toString();
        }
        if (valor instanceof Map<?, ?> mapa) {
            return escribirObjeto(mapa);
        }
        if (valor instanceof List<?> lista) {
            return String.join(",", lista.stream().map(Json::escribir).toList())
                    .transform(cuerpo -> "[" + cuerpo + "]");
        }
        return escribirTexto(valor.toString());
    }

    private static String escribirObjeto(Map<?, ?> mapa) {
        return mapa.entrySet().stream()
                .map(e -> escribirTexto(String.valueOf(e.getKey())) + ":" + escribir(e.getValue()))
                .collect(java.util.stream.Collectors.joining(",", "{", "}"));
    }

    private static String escribirTexto(String texto) {
        StringBuilder salida = new StringBuilder("\"");
        for (char c : texto.toCharArray()) {
            if (c == '"' || c == '\\') {
                salida.append('\\').append(c);
            } else if (c < ' ') {
                salida.append(String.format("\\u%04x", (int) c));
            } else {
                salida.append(c);
            }
        }
        return salida.append('"').toString();
    }
}
