package org.example.metadataanalyzer.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ColumnMetadata {
    private String name;
    private String sqlType;
    private boolean nullable;
    private Integer size;
}
