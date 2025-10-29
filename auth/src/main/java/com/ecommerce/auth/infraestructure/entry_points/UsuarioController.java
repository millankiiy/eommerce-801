package com.ecommerce.auth.infraestructure.entry_points;

import com.ecommerce.auth.domain.model.Usuario;
import com.ecommerce.auth.domain.usecase.UsuarioUseCase;
import com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository.UsuarioData;
import com.ecommerce.auth.infraestructure.mapper.UsuarioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ecommerce/usuario")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioMapper usuarioMapper;
    private final UsuarioUseCase usuariosCase;

    //OPCION NYR:

    /*@PostMapping("/save")
    public ResponseEntity<Usuario> saveUsuario(@RequestBody UsuarioData usuarioData) {
        Usuario usuarioConvertido = usuarioMapper.toUsuario(usuarioData);
        Usuario usuario = usuariosCase.guardarUsuario(usuarioConvertido);

        if (usuario.getId() != null) {
            return new ResponseEntity<>(usuario, HttpStatus.OK);
        }
        return new ResponseEntity<>(usuario, HttpStatus.NOT_FOUND);
    }*/

    //OPCION RUL:

    @PostMapping("/save")
    public ResponseEntity<?> saveUsuario(@RequestBody UsuarioData usuarioData) {
        try {
            Usuario usuarioConvertido = usuarioMapper.toUsuario(usuarioData);
            Usuario usuario = usuariosCase.guardarUsuario(usuarioConvertido);
            return new ResponseEntity<>(usuario, HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al guardar el usuario");
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<Usuario> findByIdUsuario(@PathVariable Long id) {

        Usuario usuario = usuariosCase.buscarUsuarioPorId(id);

        if (usuario.getId() != null) {
            return new ResponseEntity<>(usuario, HttpStatus.OK);
        }

        return new ResponseEntity<>(usuario, HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuarioById(@PathVariable Long id) {
        try {
            usuariosCase.eliminaUsuarioPorId(id);
            return new ResponseEntity<>(null, HttpStatus.OK);
        } catch (Exception error) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/update")
    public ResponseEntity<?> actualizarUsuario(@RequestBody UsuarioData usuarioData) {
        try {
            Usuario usuario = usuarioMapper.toUsuario(usuarioData);
            Usuario usuarioActualizado = usuariosCase.actualizarUsuario(usuario);
            return new ResponseEntity<>(usuarioActualizado, HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            //  Aquí capturamos los errores de validación (como email inválido)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno al actualizar el usuario");
        }
    }

    //OPCION NYR:

        /*@PostMapping("/login")
        public ResponseEntity<?> buscarPorEmail(@RequestParam String email, @RequestParam String password) {
            try {
                Usuario usuario = usuariosCase.buscarPorEmail(email, password);
                return ResponseEntity.ok(usuario); // Devuelve usuario si login correcto
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Email no encontrado");
  }
}
}*/


    //OPCION RUL

    /*@PostMapping("/login")
    public ResponseEntity<Usuario> buscarPorEmail(@RequestBody UsuarioData usuarioData) {
        try {
            // Mapea de infraestructura (UsuarioData) a dominio (Usuario)
            Usuario usuario = usuarioMapper.toUsuario(usuarioData);

            // Llama al caso de uso login con email y password
            Usuario usuarioValidado = usuariosCase.buscarPorEmail(usuario.getEmail(), usuario.getPassword());

            // Sitodo va bien, devuelve HTTP 200 OK con el usuario
            return ResponseEntity.ok(usuarioValidado);
        } catch (IllegalArgumentException e) {
            // Credenciales incorrectas → HTTP 401 Unauthorized
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (Exception e) {
            // Cualquier otro error → HTTP 500 Internal Server Error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}*/

    //OPCION STE

    @PostMapping("/login")
    //se usa ? para devolver un objeto(ususario) o un string si hay un error
    public ResponseEntity<?> buscarPorEmail(@RequestBody UsuarioData usuarioData) {
        try {
            Usuario usuario = usuarioMapper.toUsuario(usuarioData);
            Usuario usuarioValidado = usuariosCase.buscarPorEmail(usuario.getEmail(), usuario.getPassword());

            return ResponseEntity.ok(usuarioValidado);

        } catch (IllegalArgumentException e) {
            // Captura los mensajes personalizados del UseCase
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Usuario no encontrado");
        }
    }

}





