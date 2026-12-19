package cat.udl.eps.softarch.demo.config;

import org.junit.jupiter.api.Test;

import java.sql.DriverManager;
import static org.assertj.core.api.Assertions.*;

class DatabaseConfigTests {
    private final DatabaseConfig config = new DatabaseConfig();

    @Test
    void acceptsNeonUriAndKeepsCredentialsOutOfJdbcUrl() throws Exception {
        var source = config.dataSource(
                "postgresql://test%40role:a%3Ab+%2F@db.example.org/neondb?sslmode=require&channel_binding=require");
        assertThat(source.getUsername()).isEqualTo("test@role");
        assertThat(source.getUrl()).startsWith("jdbc:postgresql://db.example.org:5432/neondb?")
                .contains("sslmode=verify-full", "channelBinding=require")
                .doesNotContain("test%40role", "a%3Ab");
        assertThat(DriverManager.getDriver(source.getUrl()).acceptsURL(source.getUrl())).isTrue();
    }

    @Test
    void keepsExplicitPortAndDoesNotForwardArbitraryConnectionProperties() {
        var source = config.dataSource("postgres://role:test@localhost:5544/db?sslmode=disable&options=ignored");
        assertThat(source.getUrl()).startsWith("jdbc:postgresql://localhost:5544/db?")
                .contains("sslmode=verify-full").doesNotContain("options", "disable");
    }

    @Test
    void failsWithoutLeakingMalformedInput() {
        for (String invalid : new String[]{"", "postgresql://db.example.org/db", "postgres://role:private value@host/db",
                "http://role:private@host/db", "postgresql://role:private@host/", "postgresql://role:private@host:99999/db"}) {
            assertThatThrownBy(() -> config.dataSource(invalid))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("DATABASE_URL").hasMessageNotContaining("private").hasNoCause();
        }
    }
}
