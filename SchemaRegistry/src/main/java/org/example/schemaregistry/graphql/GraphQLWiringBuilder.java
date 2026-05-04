package org.example.schemaregistry.graphql;

import graphql.schema.idl.RuntimeWiring;
import org.example.schemaregistry.model.DatabaseMetadata;
import org.example.schemaregistry.model.TableMetadata;
import org.springframework.jdbc.core.JdbcTemplate;


public class GraphQLWiringBuilder {

    public static RuntimeWiring build(JdbcTemplate jdbc, DatabaseMetadata metadata) {
        try {
            String url = jdbc.getDataSource().getConnection().getMetaData().getURL();
            System.out.println("Database URL: " + url);
            System.out.println("Database user: " + jdbc.getDataSource().getConnection().getMetaData().getUserName());
        } catch (Exception e) {
            System.out.println("Could not get database URL: " + e.getMessage());
        }

        System.out.println("Available tables: " +
                metadata.getTables().stream().map(TableMetadata::getTableName).toList());

        RuntimeWiring.Builder builder = RuntimeWiring.newRuntimeWiring();

        // Регистрируем Query поля
        builder.type("Query", type -> {
            for (TableMetadata table : metadata.getTables()) {
                UniversalDataFetcher fetcher = new UniversalDataFetcher(jdbc, table);
                String fieldName = toCamelCase(table.getTableName());
                String fieldById = fieldName + "ById";

                System.out.println(">>> REGISTERING QUERY field: '" + fieldName + "' with table: '" +
                        table.getTableName() + "' (fetcher hash: " + fetcher.hashCode() + ")");

                type.dataFetcher(fieldName, fetcher.fetchAll());
                type.dataFetcher(fieldById, fetcher.fetchById());
            }
            return type;
        });

        // Регистрируем Mutation поля
        builder.type("Mutation", type -> {
            for (TableMetadata table : metadata.getTables()) {
                UniversalDataFetcher fetcher = new UniversalDataFetcher(jdbc, table);
                String typeName = toPascalCase(table.getTableName()); // Например: "UserSchemas"

                // Имена мутаций в camelCase для соответствия GraphQL конвенциям
                String createField = "create" + typeName;
                String updateField = "update" + typeName;
                String deleteField = "delete" + typeName;

                System.out.println(">>> REGISTERING MUTATION field: '" + createField + "' for table: '" +
                        table.getTableName() + "'");

                // Предполагаем, что в UniversalDataFetcher есть эти методы
                type.dataFetcher(createField, fetcher.createOne());
                type.dataFetcher(updateField, fetcher.updateOne());
                type.dataFetcher(deleteField, fetcher.deleteOne());

                // Опционально: версия delete которая возвращает удаленный объект
                // type.dataFetcher(deleteField + "AndReturn", fetcher.deleteOneAndReturn());
            }

            System.out.println("\n=== FINAL MUTATION TYPE REGISTRATION ===");
            return type;
        });

        return builder.build();
    }

    private static String toPascalCase(String name) {
        String camel = toCamelCase(name);
        return camel.substring(0, 1).toUpperCase() + camel.substring(1);
    }

    private static String toCamelCase(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }

        String[] parts = name.split("_");
        StringBuilder sb = new StringBuilder(parts[0].toLowerCase());

        for (int i = 1; i < parts.length; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(parts[i].substring(0, 1).toUpperCase());
                sb.append(parts[i].substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }
}