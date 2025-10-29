package com.ecommerce.catalogo.infraestructure.entry_points;

import com.ecommerce.catalogo.domain.exception.ProductoNoEncontradoException;
import com.ecommerce.catalogo.domain.exception.UsuarioNoEncontradoException;
import com.ecommerce.catalogo.domain.exception.StockInsuficienteException;
import com.ecommerce.catalogo.domain.model.Carrito;
import com.ecommerce.catalogo.domain.model.ItemCarrito;
import com.ecommerce.catalogo.domain.usecase.CarritoUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ecommerce/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoUseCase carritoUseCase;

    @PostMapping("/agregar")
    public ResponseEntity<?> agregarItem(@RequestParam Long usuarioId, @RequestBody ItemCarrito item) {
        try {
            // ✅ Intentamos agregar el producto al carrito
            return ResponseEntity.ok(carritoUseCase.agregarProductoAlCarrito(usuarioId, item));

        } catch (UsuarioNoEncontradoException exception) {
            // ⚠️ Usuario no encontrado → devolver 200 con mensaje
            return ResponseEntity.status(HttpStatus.OK)
                    .body("Usuario no encontrado con ID: " + usuarioId);

        } catch (ProductoNoEncontradoException exception) {
            // ⚠️ Producto no encontrado → devolver 200 con mensaje
            return ResponseEntity.status(HttpStatus.OK)
                    .body("El producto no existe: " + exception.getMessage());

        } catch (Exception exception) {
            // ⚠️ Cualquier otro error inesperado → devolver 400 con el mensaje
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error al agregar producto al carrito: " + exception.getMessage());
        }
    }


    @GetMapping
    public ResponseEntity<?> verCarrito(@RequestParam Long usuarioId) {
        try {
            Carrito carrito = carritoUseCase.verCarrito(usuarioId);

            if (carrito == null || carrito.getItems() == null || carrito.getItems().isEmpty()) {
                // ⚠️ Si no hay carrito o está vacío, devolver mensaje amigable con 200 OK
                return ResponseEntity.ok("El ID ingresado no existe o no tiene un carrito creado.");
            }

            // ✅ Si existe, devolver el carrito normalmente
            return ResponseEntity.ok(carrito);

        } catch (Exception e) {
            // ⚠️ Cualquier error inesperado
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error al consultar el carrito: " + e.getMessage());
        }
    }


    @DeleteMapping("/vaciar") public ResponseEntity<String> vaciar(@RequestParam Long carritoId) {
        carritoUseCase.vaciarCarrito(carritoId);
        return ResponseEntity.ok("Carrito vaciado correctamente"); }


    // ✅ Agregamos solo este bloque (venta) sin modificar el resto
    @PostMapping("/venta")
    public ResponseEntity<String> realizarVenta(@RequestParam Long usuarioId) {
        try {
            Carrito carrito = carritoUseCase.venta(usuarioId);
            return ResponseEntity.ok(carrito.toString());
        } catch (StockInsuficienteException e) {
            // ⚠️ Devolver 200 OK con mensaje de stock insuficiente
            return ResponseEntity.ok("Stock insuficiente: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}



