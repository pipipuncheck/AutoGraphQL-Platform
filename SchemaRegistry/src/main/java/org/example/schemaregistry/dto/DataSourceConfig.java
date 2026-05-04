package org.example.schemaregistry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataSourceConfig {

    private String sourceId;
    private String url;
    private String username;
    private String password;
    private String schemaName;
}
