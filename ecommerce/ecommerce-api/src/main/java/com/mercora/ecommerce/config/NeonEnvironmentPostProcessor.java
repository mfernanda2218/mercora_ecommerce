package com.mercora.ecommerce.config;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

/**
 * Bridges Neon env vars (DATABASE_URL / DATABASE_URL_UNPOOLED, written by
 * {@code neon env pull} / {@code neon deploy} into .env.local or .env) into
 * Spring datasource properties.
 *
 * <p>App queries use the pooled {@code DATABASE_URL}; Flyway migrations use
 * {@code DATABASE_URL_UNPOOLED} (direct connection, per Neon guidance).
 * Values already present as real environment variables take precedence over
 * the .env files, and explicit SPRING_DATASOURCE_* / SPRING_FLYWAY_* env vars
 * take precedence over the derived ones.
 */
public class NeonEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String[] ENV_FILE_CANDIDATES = {
            ".env.local", ".env",
            "../.env.local", "../.env",
            "../../.env.local", "../../.env",
            "../../../.env.local", "../../../.env"
    };

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, String> fileEnv = loadEnvFile();

        String pooled = firstNonBlank(environment.getProperty("DATABASE_URL"), fileEnv.get("DATABASE_URL"));
        if (pooled == null) {
            return;
        }
        String unpooled = firstNonBlank(environment.getProperty("DATABASE_URL_UNPOOLED"),
                fileEnv.get("DATABASE_URL_UNPOOLED"));
        if (unpooled == null) {
            unpooled = pooled;
        }

        JdbcTarget app = JdbcTarget.parse(pooled);
        JdbcTarget migrations = JdbcTarget.parse(unpooled);

        Map<String, Object> props = new LinkedHashMap<>();
        props.put("spring.datasource.url", app.url());
        if (app.username() != null) {
            props.put("spring.datasource.username", app.username());
        }
        if (app.password() != null) {
            props.put("spring.datasource.password", app.password());
        }
        props.put("spring.flyway.url", migrations.url());
        if (migrations.username() != null) {
            props.put("spring.flyway.user", migrations.username());
        }
        if (migrations.password() != null) {
            props.put("spring.flyway.password", migrations.password());
        }

        environment.getPropertySources().addAfter(
                StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                new MapPropertySource("neonEnv", props));
    }

    private static Map<String, String> loadEnvFile() {
        for (String candidate : ENV_FILE_CANDIDATES) {
            Path path = Path.of(candidate);
            if (!Files.isRegularFile(path)) {
                continue;
            }
            Properties props = new Properties();
            try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                continue;
            }
            Map<String, String> result = new LinkedHashMap<>();
            for (String name : props.stringPropertyNames()) {
                result.put(name, unquote(props.getProperty(name)));
            }
            return result;
        }
        return Map.of();
    }

    private static String unquote(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() >= 2
                && ((trimmed.startsWith("\"") && trimmed.endsWith("\""))
                        || (trimmed.startsWith("'") && trimmed.endsWith("'")))) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        return (b != null && !b.isBlank()) ? b : null;
    }

    private record JdbcTarget(String url, String username, String password) {

        static JdbcTarget parse(String databaseUrl) {
            URI uri;
            try {
                uri = URI.create(databaseUrl);
            } catch (IllegalArgumentException e) {
                throw invalidUrl();
            }
            if (uri.getHost() == null || uri.getScheme() == null
                    || !uri.getScheme().regionMatches(true, 0, "postgres", 0, 8)) {
                throw invalidUrl();
            }

            StringBuilder url = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
            if (uri.getPort() > 0) {
                url.append(':').append(uri.getPort());
            }
            url.append(uri.getPath() == null || uri.getPath().isBlank() ? "/neondb" : uri.getPath());
            if (uri.getQuery() != null && !uri.getQuery().isBlank()) {
                url.append('?').append(fixDriverParams(uri.getQuery()));
            }

            String username = null;
            String password = null;
            if (uri.getUserInfo() != null) {
                String[] parts = uri.getUserInfo().split(":", 2);
                username = decode(parts[0]);
                password = parts.length > 1 ? decode(parts[1]) : "";
            }
            return new JdbcTarget(url.toString(), username, password);
        }

        private static IllegalArgumentException invalidUrl() {
            // Não inclui a URL na mensagem: ela contém a senha do banco.
            return new IllegalArgumentException(
                    "DATABASE_URL inválida: esperado o formato postgresql://usuario:senha@host/banco");
        }

        private static String decode(String value) {
            // '+' é literal em userinfo; URLDecoder o trataria como espaço.
            return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
        }

        // pgjdbc expects camelCase params; Neon URLs use snake_case.
        private static String fixDriverParams(String query) {
            StringBuilder fixed = new StringBuilder();
            for (String param : query.split("&")) {
                if (param.regionMatches(true, 0, "channel_binding=", 0, "channel_binding=".length())) {
                    fixed.append("channelBinding=").append(param.substring("channel_binding=".length()));
                } else {
                    fixed.append(param);
                }
                fixed.append('&');
            }
            fixed.setLength(fixed.length() - 1);
            return fixed.toString();
        }
    }
}
