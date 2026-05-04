package org.example.metadataanalyzer.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "db_metadata")
public class DatabaseMetadata {
    @Id
    private String sourceId;
    private List<TableMetadata> tables = new ArrayList<>();
}
