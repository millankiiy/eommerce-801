package com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.Length;

@Entity
@Table(name = "usuarios")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UsuarioData {

    @Id //Jakarta
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String nombre;
    private String email;
    @Column(length = 100, nullable = false)
    private String password;
    private String role;
    private Integer edad;
}

