import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Окремий тип для створення з'єднання з базою даних.
 * Параметри (url, user, password) читаються з файлу властивостей.
 */
public class DatabaseConnection {

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection(String propertiesPath) throws IOException {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(propertiesPath)) {
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
        if (url == null || user == null) {
            throw new IOException("У файлі " + propertiesPath + " мають бути db.url, db.user, db.password");
        }
    }

    /** Відкриває нове з'єднання; закривати його має викликач (try-with-resources). */
    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password == null ? "" : password);
    }
}
