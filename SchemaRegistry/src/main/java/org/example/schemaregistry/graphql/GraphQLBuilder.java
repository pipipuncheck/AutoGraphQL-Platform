package org.example.schemaregistry.graphql;

import graphql.GraphQL;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import org.example.schemaregistry.model.DatabaseMetadata;
import org.springframework.jdbc.core.JdbcTemplate;

public class GraphQLBuilder {

    public static GraphQL build(String sdl, DatabaseMetadata metadata, JdbcTemplate jdbc) {

        if (sdl.startsWith("\"") && sdl.endsWith("\"")) {
            sdl = sdl.substring(1, sdl.length() - 1);
        }
        TypeDefinitionRegistry typeRegistry = new SchemaParser().parse(sdl);
        RuntimeWiring wiring = GraphQLWiringBuilder.build(jdbc, metadata);
        GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(typeRegistry, wiring);
        return GraphQL.newGraphQL(schema).build();
    }
}