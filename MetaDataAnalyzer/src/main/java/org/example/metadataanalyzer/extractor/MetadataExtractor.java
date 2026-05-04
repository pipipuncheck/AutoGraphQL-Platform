package org.example.metadataanalyzer.extractor;

import org.example.metadataanalyzer.dto.DataSourceConfig;
import org.example.metadataanalyzer.model.DatabaseMetadata;

import java.sql.SQLException;

public interface MetadataExtractor {
    DatabaseMetadata extract(DataSourceConfig config) throws SQLException;
}

