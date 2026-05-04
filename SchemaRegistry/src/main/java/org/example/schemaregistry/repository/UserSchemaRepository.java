package org.example.schemaregistry.repository;


import org.example.schemaregistry.model.UserSchema;
import org.example.schemaregistry.model.UserSchemaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserSchemaRepository extends JpaRepository<UserSchema, UserSchemaId> {

    @Query(value = "SELECT schema_id from user_schemas WHERE user_id = :userId",
            nativeQuery = true)
    List<String> getAllSchemaIds(@Param("userId") UUID userId);

    @Modifying
    @Transactional
    @Query(value = "DELETE from user_schemas WHERE schema_id = :sourceId",
    nativeQuery = true)
    void deleteBySchemaId(@Param("sourceId") String sourceId);
}
