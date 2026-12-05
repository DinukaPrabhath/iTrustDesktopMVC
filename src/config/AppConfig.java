package config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Central application configuration.
 *
 * <p>Resolution order for every key (highest priority first):
 * <ol>
 *   <li>Environment variable (e.g. {@code ITRUST_DB_URL})</li>
 *   <li>External file {@code ./db.properties} next to the running app</li>
 *   <li>Bundled classpath resource {@code /config/db.properties}</li>
 *   <li>Built-in development default</li>
 * </ol>
 * Credentials therefore never have to live in source code.
 */
public final class AppConfig {

    private static final Logger LOG = Logger.getLogger(AppConfig.class.getName());
    private static final Properties PROPS = load();

    private AppConfig() { }

    public static String dbUrl()      { return get("db.url", "jdbc:mysql://localhost:3306/itrust_db"); }
    public static String dbUser()     { return get("db.user", "root"); }
    public static String dbPassword() { return get("db.password", ""); }

    private static String get(String key, String defaultValue) {
        String env = System.getenv("ITRUST_" + key.replace('.', '_').toUpperCase());
        if (env != null) {
            return env;
        }
        return PROPS.getProperty(key, defaultValue);
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = AppConfig.class.getResourceAsStream("/config/db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Could not read bundled db.properties", e);
        }
        Path external = Path.of("db.properties");
        if (Files.isRegularFile(external)) {
            try (InputStream in = Files.newInputStream(external)) {
                props.load(in);
            } catch (IOException e) {
                LOG.log(Level.WARNING, "Could not read external db.properties", e);
            }
        }
        return props;
    }
}
