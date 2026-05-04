package org.example.schemaregistry.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
@Document(collection = "generated_schemas")
@AllArgsConstructor
@NoArgsConstructor
public class GeneratedSchema {
    @Id
    private String sourceId;
    private String url;
    private String username;
    private String password;
    private String schemaContent;
    private String schemaName;
}