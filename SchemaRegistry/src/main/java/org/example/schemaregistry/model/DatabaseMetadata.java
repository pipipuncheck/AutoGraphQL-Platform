package org.example.schemaregistry.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DatabaseMetadata {
    private UUID sourceId;
    private List<TableMetadata> tables = new ArrayList<>();
}
