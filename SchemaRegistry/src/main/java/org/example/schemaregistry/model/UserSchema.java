package org.example.schemaregistry.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_schemas")
public class UserSchema {

    @EmbeddedId
    private UserSchemaId id;
}
