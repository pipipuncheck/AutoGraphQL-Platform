package org.example.schemaregistry.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DynamicDataSourceContextHolder {
    private static final ThreadLocal<JdbcTemplate> currentJdbcTemplate = new ThreadLocal<>();

    public static void setCurrentJdbcTemplate(JdbcTemplate jdbcTemplate) {
        currentJdbcTemplate.set(jdbcTemplate);
    }

    public static JdbcTemplate getCurrentJdbcTemplate() {
        return currentJdbcTemplate.get();
    }

    public static void clear() {
        currentJdbcTemplate.remove();
    }
}