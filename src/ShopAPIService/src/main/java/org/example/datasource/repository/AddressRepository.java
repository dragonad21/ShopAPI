package org.example.datasource.repository;

import org.example.datasource.entites.AddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<AddressEntity, UUID> {
}