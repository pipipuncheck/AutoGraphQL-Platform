package org.example.metadataanalyzer.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForeignKeyMetadata {
    private String columnName;
    private String referencedTable;
    private String referencedColumn;
}
