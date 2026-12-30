package org.example.datasource.repository;

import org.example.datasource.entites.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {
    List<ClientEntity> findByNameAndSurname(String name, String surname);
}
