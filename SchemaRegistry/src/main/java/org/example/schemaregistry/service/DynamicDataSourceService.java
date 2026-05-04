package org.example.schemaregistry.service;

import com.zaxxer.hikari.HikariDataSource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.schemaregistry.dto.DataSourceConfig;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Data
public class DynamicDataSourceService {

    // Кэш подключений по sourceId
    private final Map<String, JdbcTemplate> jdbcTemplateCache = new ConcurrentHashMap<>();

    // подключение к users_db
    private final JdbcTemplate usersJdbcTemplate;

    public DynamicDataSourceService(JdbcTemplate usersJdbcTemplate) {
        this.usersJdbcTemplate = usersJdbcTemplate;
    }

    public JdbcTemplate getOrCreateJdbcTemplate(DataSourceConfig config) {
        return jdbcTemplateCache.computeIfAbsent(config.getSourceId(), id -> {
            HikariDataSource dataSource = new HikariDataSource();
            dataSource.setJdbcUrl(config.getUrl());
            dataSource.setUsername(config.getUsername());
            dataSource.setPassword(config.getPassword());
            dataSource.setMaximumPoolSize(10); // можно вынести в конфиг
            dataSource.setConnectionTimeout(30000);
            dataSource.setIdleTimeout(600000);
            dataSource.setMaxLifetime(1800000);

            System.out.println("Created new connection pool for source: " + config.getSourceId() +
                    " URL: " + config.getUrl());

            return new JdbcTemplate(dataSource);
        });
    }

    public void removeJdbcTemplate(String sourceId) {
        JdbcTemplate jdbcTemplate = jdbcTemplateCache.remove(sourceId);
        if (jdbcTemplate != null && jdbcTemplate.getDataSource() != null) {
            DataSource ds = jdbcTemplate.getDataSource();
            if (ds instanceof HikariDataSource) {
                ((HikariDataSource) ds).close();
                System.out.println("Closed connection pool for source: " + sourceId);
            }
        }
    }
}