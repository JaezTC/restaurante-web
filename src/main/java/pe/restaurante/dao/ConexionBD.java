package pe.restaurante.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Fábrica de conexiones JDBC. La URL se puede cambiar con la propiedad
 * de sistema {@code db.url} (por ejemplo, para apuntar a otra base de datos).
 */
public class ConexionBD {

    public static final String URL_POR_DEFECTO = "jdbc:h2:./datos/restaurante;DB_CLOSE_DELAY=-1";
    private static final String SCRIPT_ESQUEMA = "/schema.sql";

    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionBD(String url) {
        this(url, "sa", "");
    }

    public ConexionBD(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    public static ConexionBD desdePropiedadesDelSistema() {
        return new ConexionBD(
                System.getProperty("db.url", URL_POR_DEFECTO),
                System.getProperty("db.usuario", "sa"),
                System.getProperty("db.clave", ""));
    }

    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    /** Crea las tablas y carga los datos iniciales si aún no existen. */
    public void inicializarEsquema() {
        try (Connection cn = abrir(); Statement st = cn.createStatement()) {
            for (String sentencia : leerScript().split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudo inicializar la base de datos", e);
        }
    }

    private String leerScript() {
        try (InputStream in = ConexionBD.class.getResourceAsStream(SCRIPT_ESQUEMA)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró " + SCRIPT_ESQUEMA);
            }
            return quitarComentarios(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new DatosException("No se pudo leer " + SCRIPT_ESQUEMA, e);
        }
    }

    private static String quitarComentarios(String sql) {
        return sql.replaceAll("(?m)^\\s*--.*$", "");
    }
}
