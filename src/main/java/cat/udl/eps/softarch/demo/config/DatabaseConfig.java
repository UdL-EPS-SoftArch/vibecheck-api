package cat.udl.eps.softarch.demo.config;

import org.apache.tomcat.jdbc.pool.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;

@Configuration
@Profile("postgres")
public class DatabaseConfig {
    @Bean
    public DataSource dataSource(@Value("${DATABASE_URL:}") String connection) {
        URI uri;
        try {
            uri = new URI(connection);
        } catch (URISyntaxException ignored) {
            // The original exception includes the password-bearing input.
            throw invalidUrl();
        }

        int port = uri.getPort() == -1 ? 5432 : uri.getPort();
        if (!("postgresql".equals(uri.getScheme()) || "postgres".equals(uri.getScheme()))
                || uri.getHost() == null || port < 1 || port > 65535
                || uri.getFragment() != null || !uri.getRawPath().matches("/[a-zA-Z0-9_.-]+")
                || uri.getRawUserInfo() == null || !uri.getRawUserInfo().contains(":")) {
            throw invalidUrl();
        }
        String[] login = uri.getUserInfo().split(":", 2);
        if (login[0].isBlank() || login[1].isEmpty()) {
            throw invalidUrl();
        }

        // Use the JVM trust store. Only translate supported Neon options to pgJDBC.
        String url = "jdbc:postgresql://" + uri.getHost() + ":" + port + uri.getRawPath()
                + "?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory";
        if (uri.getRawQuery() != null && Arrays.asList(uri.getRawQuery().split("&")).contains("channel_binding=require")) {
            url += "&channelBinding=require";
        }

        DataSource source = new DataSource();
        source.setUrl(url);
        source.setUsername(login[0]);
        source.setPassword(login[1]);
        source.setInitialSize(1);
        source.setMinIdle(0);
        source.setMaxIdle(2);
        source.setMaxActive(5);
        source.setTestOnBorrow(true);
        source.setValidationQuery("SELECT 1");
        return source;
    }

    private IllegalArgumentException invalidUrl() {
        return new IllegalArgumentException("Set DATABASE_URL to a valid PostgreSQL connection URI.");
    }
}
