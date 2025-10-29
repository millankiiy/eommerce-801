package com.ecommerce.auth.domain.usecase;

import com.ecommerce.auth.domain.model.Usuario;
import com.ecommerce.auth.domain.model.gateway.EncrypterGateway;
import com.ecommerce.auth.domain.model.gateway.UsuarioGateway;
import lombok.RequiredArgsConstructor;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

@RequiredArgsConstructor
public class UsuarioUseCase {

    private final UsuarioGateway usuarioGateway;
    private final EncrypterGateway encrypterGateway;

    public Usuario guardarUsuario(Usuario usuario){
        validarEmail(usuario.getEmail());
        validarPassword(usuario.getPassword());

        if(usuario.getNombre() == null && usuario.getPassword() == null){
            throw new NullPointerException("Nombre o contraseña del usuario nulo, ojo con eso manito");
        }
        if(usuario.getEdad() < 18){
            System.out.println("ojo con eso manito!!!");
        }

        String passwordEncrypt = encrypterGateway.encrypt(usuario.getPassword());
        usuario.setPassword(passwordEncrypt);
        return usuarioGateway.guardarUsuario(usuario);
    }

    private void validarEmail(String email) {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("El email no puede estar vacío");
        }

        String regex = "^[A-Za-z0-9._%+-]+@[A-Za-z]+\\.(com|co|edu\\.co)$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(email);

        if (!matcher.matches()) {
            throw new IllegalArgumentException("Correo inválido. Ejemplo válido: ejemplo@dominio.com o ejemplo@dominio.edu.co");
        }
    }

    // Validación de contraseña segura
    private void validarPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }

        // Debe tener al menos 7 caracteres, una mayúscula, una minúscula, un número y un carácter especial
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-={}\\[\\]:;\"'<>,.?/]).{7,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(password);

        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 7 caracteres, incluir una mayúscula, una minúscula, un número y un carácter especial"
            );
        }
    }

    public Void eliminaUsuarioPorId(Long id){
        try{
            usuarioGateway.eliminarUsuario(id);
        } catch (Exception error){
            System.out.println(error.getMessage());
        }
        return null;
    }

    public Usuario buscarUsuarioPorId (Long id){
        try{
            return usuarioGateway.buscarPorId(id);
        } catch (Exception error){
            System.out.println(error.getMessage());
            return new Usuario();
        }
    }

    public Usuario actualizarUsuario (Usuario usuario) {
        validarEmail(usuario.getEmail());

        if (usuario.getId() == null) {
            throw new IllegalArgumentException("El id es obligatorio para actualizar");
        }

        if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
            validarPassword(usuario.getPassword());
            usuario.setPassword(encrypterGateway.encrypt(usuario.getPassword()));
        } else {
            Usuario existente = usuarioGateway.buscarPorId(usuario.getId());
            usuario.setPassword(existente.getPassword());
        }

        return usuarioGateway.actualizarUsuario(usuario);
    }

    public Usuario buscarPorEmail(String email, String password) {
        validarEmail(email);
        Usuario usuario = usuarioGateway.buscarPorEmail(email);

        if (usuario == null) {
            throw new IllegalArgumentException("Email: " + email + " no encontrado en la base de datos");
        }

        boolean passwordOk = encrypterGateway.checkPass(password, usuario.getPassword());

        if (!passwordOk) {
            throw new IllegalArgumentException("Contraseña incorrecta");
        }

        return usuario;
    }
}

