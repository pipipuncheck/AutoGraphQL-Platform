package org.example.metadataanalyzer.extractor;

import lombok.extern.slf4j.Slf4j;
import org.example.metadataanalyzer.dto.DataSourceConfig;
import org.example.metadataanalyzer.model.ColumnMetadata;
import org.example.metadataanalyzer.model.DatabaseMetadata;
import org.example.metadataanalyzer.model.ForeignKeyMetadata;
import org.example.metadataanalyzer.model.TableMetadata;
import org.springframework.stereotype.Service;

import java.sql.*;

@Service
@Slf4j
public class PostgresMetadataExtractor implements MetadataExtractor {

    @Override
    public DatabaseMetadata extract(DataSourceConfig config) throws SQLException {
        log.info("Connecting to: {}", config.getUrl());
        log.info("With username: {}", config.getUsername());
        DatabaseMetadata databaseMetadata = new DatabaseMetadata();
        databaseMetadata.setSourceId(config.getSourceId());

        try (Connection connection = DriverManager.getConnection(
                config.getUrl(),
                config.getUsername(),
                config.getPassword())) {

            DatabaseMetaData metaData = connection.getMetaData();

            log.info("Connected to database: {}", connection.getCatalog());
            log.info("Database version: {}", metaData.getDatabaseProductVersion());

            try (ResultSet tablesRs = metaData.getTables(
                    null,
                    "public",
                    "%",
                    new String[]{"TABLE"}
            )) {
                log.info("Found tables in 'public' schema:");
                while (tablesRs.next()) {
                    TableMetadata table = new TableMetadata();
                    table.setTableName(tablesRs.getString("TABLE_NAME"));
                    table.setSchema(tablesRs.getString("TABLE_SCHEM"));

                    extractColumns(metaData, table);
                    extractPrimaryKeys(metaData, table);
                    extractForeignKeys(metaData, table);

                    databaseMetadata.getTables().add(table);
                }
            }

        }

        return databaseMetadata;
    }

    private void extractColumns(DatabaseMetaData metaData, TableMetadata table) throws SQLException {
        try (ResultSet columnsRs = metaData.getColumns(
                null,
                table.getSchema(),
                table.getTableName(),
                "%"
        )) {
            while (columnsRs.next()) {
                ColumnMetadata column = new ColumnMetadata();
                column.setName(columnsRs.getString("COLUMN_NAME"));
                column.setSqlType(columnsRs.getString("TYPE_NAME"));
                column.setNullable(
                        DatabaseMetaData.columnNullable ==
                                columnsRs.getInt("NULLABLE")
                );
                column.setSize(columnsRs.getInt("COLUMN_SIZE"));

                table.getColumns().add(column);
            }
        }
    }

    private void extractPrimaryKeys(DatabaseMetaData metaData, TableMetadata table) throws SQLException {
        try (ResultSet pkRs = metaData.getPrimaryKeys(
                null,
                table.getSchema(),
                table.getTableName()
        )) {
            while (pkRs.next()) {
                table.getPrimaryKeys().add(pkRs.getString("COLUMN_NAME"));
            }
        }
    }

    private void extractForeignKeys(DatabaseMetaData metaData, TableMetadata table) throws SQLException {
        try (ResultSet fkRs = metaData.getImportedKeys(
                null,
                table.getSchema(),
                table.getTableName()
        )) {
            while (fkRs.next()) {
                ForeignKeyMetadata fk = new ForeignKeyMetadata();
                fk.setColumnName(fkRs.getString("FKCOLUMN_NAME"));
                fk.setReferencedTable(fkRs.getString("PKTABLE_NAME"));
                fk.setReferencedColumn(fkRs.getString("PKCOLUMN_NAME"));

                table.getForeignKeys().add(fk);
            }
        }
    }
}