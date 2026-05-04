package org.example.metadataanalyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.metadataanalyzer.dto.enums.Status;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetadataEvent {
    private String sourceId;
    private Status status;
}