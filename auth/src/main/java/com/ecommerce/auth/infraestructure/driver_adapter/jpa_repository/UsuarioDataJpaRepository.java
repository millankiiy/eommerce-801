package com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioDataJpaRepository extends JpaRepository<UsuarioData, Long> {    //jpa permite realizar las consultas

    // Buscar usuario por correo opcional porque puede arrojar una valor o no
    Optional<UsuarioData> findByEmail(String email);
}
