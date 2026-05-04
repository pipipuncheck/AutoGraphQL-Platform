package org.example.schemaregistry.graphql;

import graphql.schema.DataFetcher;
import lombok.RequiredArgsConstructor;
import org.example.schemaregistry.model.ColumnMetadata;
import org.example.schemaregistry.model.TableMetadata;
import org.example.schemaregistry.util.DynamicDataSourceContextHolder;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class UniversalDataFetcher {

    private final JdbcTemplate usersJdbcTemplate;
    private final TableMetadata table;


    public DataFetcher<List<Map<String, Object>>> fetchAll() {
        return env -> {
            JdbcTemplate jdbcTemplate = DynamicDataSourceContextHolder.getCurrentJdbcTemplate();

            if (jdbcTemplate == null) {
                jdbcTemplate = usersJdbcTemplate;
                System.out.println("Using metadata database for query");
            } else {
                System.out.println("Using external database for query");
            }

            String tableName = table.getTableName();

            Map<String, Object> filter = env.getArgument("filter");
            Integer limit = env.getArgument("limit");
            Integer offset = env.getArgument("offset");
            Object source = env.getSource();

            StringBuilder sql = new StringBuilder("SELECT * FROM " + tableName);
            List<Object> params = new ArrayList<>();
            List<String> conditions = new ArrayList<>();

            if (source != null) {
                String parentTypeName = getParentTypeName(env);
                String parentId = extractParentId(source);

                if (parentId != null) {
                    String fkColumn = getForeignKeyColumn(parentTypeName, tableName);
                    conditions.add(fkColumn + " = ?");
                    params.add(parentId);
                }
            }

            if (filter != null && !filter.isEmpty()) {
                for (Map.Entry<String, Object> entry : filter.entrySet()) {
                    String fieldName = entry.getKey();
                    Object value = entry.getValue();

                    String columnName = toSnakeCase(fieldName);

                    ColumnMetadata column = findColumnMetadata(columnName);

                    Object convertedValue = convertValueToColumnType(value, column);

                    conditions.add(columnName + " = ?");
                    params.add(convertedValue);
                }
            }

            if (!conditions.isEmpty()) {
                sql.append(" WHERE ");
                sql.append(String.join(" AND ", conditions));
            }

            if (limit != null) {
                sql.append(" LIMIT ?");
                params.add(limit);
            }
            if (offset != null) {
                sql.append(" OFFSET ?");
                params.add(offset);
            }

            System.out.println("Executing SQL: " + sql);
            System.out.println("With params: " + params);

            List<Map<String, Object>> results = jdbcTemplate.queryForList(sql.toString(), params.toArray());

            List<Map<String, Object>> convertedResults = new ArrayList<>();
            for (Map<String, Object> row : results) {
                convertedResults.add(convertKeysToCamelCase(row));
            }

            return convertedResults;
        };
    }

    public DataFetcher<Map<String, Object>> fetchById() {
        return env -> {
            JdbcTemplate jdbcTemplate = DynamicDataSourceContextHolder.getCurrentJdbcTemplate();

            if (jdbcTemplate == null) {
                jdbcTemplate = usersJdbcTemplate;
                System.out.println("Using metadata database for query");
            } else {
                System.out.println("Using external database for query");
            }

            Object id = env.getArgument("id");
            String pk = table.getPrimaryKeys().get(0);

            ColumnMetadata pkColumn = findColumnMetadata(pk);
            Object convertedId = convertValueToColumnType(id, pkColumn);

            String sql = "SELECT * FROM " + table.getTableName() + " WHERE " + pk + " = ?";

            System.out.println("Executing fetchById SQL: " + sql + " with id: " + id + " converted to: " + convertedId);

            try {
                Map<String, Object> result = jdbcTemplate.queryForMap(sql, convertedId);
                return convertKeysToCamelCase(result);
            } catch (Exception e) {
                System.err.println("Error executing fetchById: " + e.getMessage());
                throw e;
            }
        };
    }

    private String getParentTypeName(graphql.schema.DataFetchingEnvironment env) {
        graphql.schema.GraphQLType parentType = env.getParentType();
        if (parentType instanceof graphql.schema.GraphQLObjectType) {
            return ((graphql.schema.GraphQLObjectType) parentType).getName();
        }
        return "Query";
    }

    private ColumnMetadata findColumnMetadata(String columnName) {
        return table.getColumns().stream()
                .filter(col -> col.getName().equalsIgnoreCase(columnName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Column '" + columnName + "' not found in table '" + table.getTableName() + "'"));
    }

    private Object convertValueToColumnType(Object value, ColumnMetadata column) {
        if (value == null) return null;

        String sqlType = column.getSqlType().toLowerCase();
        String valueStr = value.toString().trim();

        try {
            if (sqlType.contains("int") || sqlType.contains("serial") || sqlType.contains("bigint")) {
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                } else {
                    try {
                        return Long.parseLong(valueStr);
                    } catch (NumberFormatException e) {
                        return valueStr;
                    }
                }
            }
            else if (sqlType.contains("bool") || sqlType.contains("boolean")) {
                if (value instanceof Boolean) {
                    return value;
                } else {
                    return Boolean.parseBoolean(valueStr);
                }
            }
            else if (sqlType.contains("float") || sqlType.contains("double") ||
                    sqlType.contains("numeric") || sqlType.contains("decimal") ||
                    sqlType.contains("real")) {
                if (value instanceof Number) {
                    return ((Number) value).doubleValue();
                } else {
                    try {
                        return Double.parseDouble(valueStr);
                    } catch (NumberFormatException e) {
                        return valueStr;
                    }
                }
            }
            else if (sqlType.contains("uuid")) {
                try {
                    return java.util.UUID.fromString(valueStr);
                } catch (IllegalArgumentException e) {
                    return valueStr;
                }
            }
            else {
                return valueStr;
            }
        } catch (Exception e) {
            System.err.println("Error converting value '" + value + "' to type " + sqlType + ": " + e.getMessage());
            return valueStr;
        }
    }

    public DataFetcher<Map<String, Object>> createOne() {
        return env -> {

            JdbcTemplate jdbcTemplate = DynamicDataSourceContextHolder.getCurrentJdbcTemplate();

            if (jdbcTemplate == null) {
                jdbcTemplate = usersJdbcTemplate;
                System.out.println("Using metadata database for query");
            } else {
                System.out.println("Using external database for query");
            }

            Map<String, Object> input = env.getArgument("input");
            String tableName = table.getTableName();

            List<String> columns = new ArrayList<>();
            List<String> placeholders = new ArrayList<>();
            List<Object> values = new ArrayList<>();

            for (Map.Entry<String, Object> entry : input.entrySet()) {
                String fieldName = entry.getKey();
                Object value = entry.getValue();

                String columnName = toSnakeCase(fieldName);

                ColumnMetadata column = findColumnMetadata(columnName);

                Object convertedValue = convertValueToColumnType(value, column);

                columns.add(columnName);
                placeholders.add("?");
                values.add(convertedValue);
            }

            String sql = String.format(
                    "INSERT INTO %s (%s) VALUES (%s) RETURNING *",
                    tableName,
                    String.join(", ", columns),
                    String.join(", ", placeholders)
            );

            System.out.println("Executing createOne SQL: " + sql);
            System.out.println("With values: " + values);

            try {
                Map<String, Object> result = jdbcTemplate.queryForMap(sql, values.toArray());
                return convertKeysToCamelCase(result);
            } catch (Exception e) {
                System.err.println("Error executing createOne: " + e.getMessage());
                throw e;
            }
        };
    }

    public DataFetcher<Map<String, Object>> updateOne() {
        return env -> {

            JdbcTemplate jdbcTemplate = DynamicDataSourceContextHolder.getCurrentJdbcTemplate();

            if (jdbcTemplate == null) {
                jdbcTemplate = usersJdbcTemplate;
                System.out.println("Using metadata database for query");
            } else {
                System.out.println("Using external database for query");
            }
            Object id = env.getArgument("id");
            Map<String, Object> input = env.getArgument("input");
            String tableName = table.getTableName();
            String pk = table.getPrimaryKeys().get(0);

            ColumnMetadata pkColumn = findColumnMetadata(pk);
            Object convertedId = convertValueToColumnType(id, pkColumn);

            List<String> setClauses = new ArrayList<>();
            List<Object> values = new ArrayList<>();

            for (Map.Entry<String, Object> entry : input.entrySet()) {
                String fieldName = entry.getKey();
                Object value = entry.getValue();

                String columnName = toSnakeCase(fieldName);

                ColumnMetadata column = findColumnMetadata(columnName);

                Object convertedValue = convertValueToColumnType(value, column);

                setClauses.add(columnName + " = ?");
                values.add(convertedValue);
            }

            values.add(convertedId);

            String sql = String.format(
                    "UPDATE %s SET %s WHERE %s = ? RETURNING *",
                    tableName,
                    String.join(", ", setClauses),
                    pk
            );

            System.out.println("Executing updateOne SQL: " + sql);
            System.out.println("With values: " + values);

            try {
                Map<String, Object> result = jdbcTemplate.queryForMap(sql, values.toArray());
                return convertKeysToCamelCase(result);
            } catch (Exception e) {
                System.err.println("Error executing updateOne: " + e.getMessage());
                throw e;
            }
        };
    }

    public DataFetcher<Boolean> deleteOne() {
        return env -> {

            JdbcTemplate jdbcTemplate = DynamicDataSourceContextHolder.getCurrentJdbcTemplate();

            if (jdbcTemplate == null) {
                jdbcTemplate = usersJdbcTemplate;
                System.out.println("Using metadata database for query");
            } else {
                System.out.println("Using external database for query");
            }
            Object id = env.getArgument("id");
            String tableName = table.getTableName();
            String pk = table.getPrimaryKeys().get(0);

            ColumnMetadata pkColumn = findColumnMetadata(pk);
            Object convertedId = convertValueToColumnType(id, pkColumn);

            String sql = "DELETE FROM " + tableName + " WHERE " + pk + " = ?";

            System.out.println("Executing deleteOne SQL: " + sql + " with id: " + id + " converted to: " + convertedId);

            try {
                int rowsAffected = jdbcTemplate.update(sql, convertedId);
                return rowsAffected > 0;
            } catch (Exception e) {
                System.err.println("Error executing deleteOne: " + e.getMessage());
                throw e;
            }
        };
    }

    private String toCamelCase(String snakeCase) {
        if (snakeCase == null || snakeCase.isEmpty()) {
            return snakeCase;
        }

        if (!snakeCase.contains("_")) {
            return snakeCase;
        }

        String[] parts = snakeCase.split("_");
        StringBuilder sb = new StringBuilder(parts[0].toLowerCase());

        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(parts[i].substring(0, 1).toUpperCase());
                sb.append(parts[i].substring(1).toLowerCase());
            }
        }

        return sb.toString();
    }

    private String toSnakeCase(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }

        StringBuilder sb = new StringBuilder();
        for (char c : camelCase.toCharArray()) {
            if (Character.isUpperCase(c)) {
                sb.append('_').append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private Map<String, Object> convertKeysToCamelCase(Map<String, Object> original) {
        Map<String, Object> converted = new HashMap<>();
        for (Map.Entry<String, Object> entry : original.entrySet()) {
            converted.put(toCamelCase(entry.getKey()), entry.getValue());
        }
        return converted;
    }

    private String extractParentId(Object source) {
        if (source instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) source;
            Object id = map.get("id");
            if (id == null) {
                id = map.get("ID");
            }
            if (id == null) {
                for (String key : map.keySet()) {
                    if (key.toLowerCase().endsWith("id")) {
                        id = map.get(key);
                        break;
                    }
                }
            }
            return id != null ? String.valueOf(id) : null;
        }
        return null;
    }

    private String getForeignKeyColumn(String parentType, String childTable) {
        String parentTable = parentType.toLowerCase();

        if (parentTable.endsWith("s")) {
            parentTable = parentTable.substring(0, parentTable.length() - 1);
        }

        return parentTable + "_id";
    }
}