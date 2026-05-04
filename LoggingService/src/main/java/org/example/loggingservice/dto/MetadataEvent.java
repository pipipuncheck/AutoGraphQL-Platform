package org.example.loggingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.loggingservice.dto.enums.Status;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetadataEvent {
    private String sourceId;
    private Status status;
}
