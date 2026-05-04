package org.example.schemaregistry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.schemaregistry.dto.enums.Status;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SchemaEvent {
    private String sourceId;
    private Status status;
}
