package com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository;

import com.ecommerce.auth.domain.model.Usuario;
import com.ecommerce.auth.domain.model.gateway.UsuarioGateway;
import com.ecommerce.auth.infraestructure.mapper.UsuarioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

// implementacion ,implementas infraestructura con dominio

@Repository   //clase de base de datos
@RequiredArgsConstructor

public class UsuarioGatewayImpl implements UsuarioGateway {

    private final UsuarioMapper usuarioMapper;
    private final UsuarioDataJpaRepository repository;

    @Override
    public Usuario guardarUsuario(Usuario usuario) {
        UsuarioData usuarioData = usuarioMapper.toData(usuario);
        return usuarioMapper.toUsuario(repository.save(usuarioData));
    }

    @Override
    public void eliminarUsuario(Long id) {
        repository.deleteById(id);

    }

    @Override
    public Usuario buscarPorId(Long id) {

        // return usuarioMapper.toUsuario(repository.findById(id).get());
        return repository.findById(id)
                .map( usuarioData -> usuarioMapper.toUsuario(usuarioData))
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @Override
    public Usuario actualizarUsuario(Usuario usuario) {
        UsuarioData usuarioDataActualizar = usuarioMapper.toData(usuario);  //Mapear el usuarioData para repository JPA dependencia (entidad)

        if (!repository.existsById(usuarioDataActualizar.getId())){ //verificar si el usuario existe
            throw new RuntimeException("Usuario con el id" + usuarioDataActualizar.getId() + "no se encontro"+ "");
        }
        return usuarioMapper.toUsuario(repository.save(usuarioDataActualizar));
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        // Buscar el usuario en la BD usando el repository
        UsuarioData usuarioData = repository.findByEmail(email).orElseThrow(() -> new RuntimeException("Usuario con email " + email + " no encontrado")); //exepcion

        // Mapear la entidad a dominio (convierte los objetos de java a objetos de base de datos)
        return usuarioMapper.toUsuario(usuarioData);
}


}


