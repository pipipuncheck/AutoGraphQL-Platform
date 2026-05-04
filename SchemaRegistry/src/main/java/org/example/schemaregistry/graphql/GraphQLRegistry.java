package org.example.schemaregistry.graphql;

import graphql.GraphQL;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class GraphQLRegistry {
    private final ConcurrentHashMap<String, GraphQL> instances = new ConcurrentHashMap<>();

    public void register(String sourceId, GraphQL graphQL) {
        instances.put(sourceId, graphQL);
    }

    public GraphQL get(String sourceId) {
        GraphQL graphQL = instances.get(sourceId);
        if (graphQL == null) {
            throw new RuntimeException("GraphQL schema not found for sourceId: " + sourceId);
        }
        return graphQL;
    }
}
