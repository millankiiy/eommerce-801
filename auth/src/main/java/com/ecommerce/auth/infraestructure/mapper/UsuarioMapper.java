package com.ecommerce.auth.infraestructure.mapper;

import com.ecommerce.auth.domain.model.Usuario;
import com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository.UsuarioData;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public Usuario toUsuario(UsuarioData usuarioData) {  //se cambia el tipo de variable no la variable en si
        return new Usuario(
                usuarioData.getId(),
                usuarioData.getNombre(),
                usuarioData.getEmail(),
                usuarioData.getPassword(),
                usuarioData.getRole(),
                usuarioData.getEdad()
        );
    }

    public UsuarioData toData(Usuario Usuario) {

        return new UsuarioData(
                Usuario.getId(),
                Usuario.getNombre(),
                Usuario.getEmail(),
                Usuario.getPassword(),
                Usuario.getRole(),
                Usuario.getEdad()
        );
    }
}