package org.example.datasource.repository;

import org.example.datasource.entites.SupplierEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SupplierRepository extends JpaRepository<SupplierEntity, UUID> {
}