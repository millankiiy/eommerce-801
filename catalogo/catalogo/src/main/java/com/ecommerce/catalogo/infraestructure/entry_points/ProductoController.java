package com.ecommerce.catalogo.infraestructure.entry_points;

import com.ecommerce.catalogo.domain.model.Producto;
import com.ecommerce.catalogo.domain.usecase.ProductoUseCase;
import com.ecommerce.catalogo.infraestructure.driver_adapters.jpa_repository.producto.ProductoData;
import com.ecommerce.catalogo.infraestructure.mapper.MapperProducto; // ✅ importa tu mapper real
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ecommerce/producto")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoUseCase useCase;
    private final MapperProducto mapper; // ✅ se inyecta correctamente

    @PostMapping
    public ResponseEntity<Producto> guardar(@RequestBody Producto producto) {
        return ResponseEntity.ok(useCase.guardarProducto(producto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(useCase.obtenerProducto(id));
    }

    @GetMapping
    public ResponseEntity<List<Producto>> obtenerTodos() {
        return ResponseEntity.ok(useCase.obtenerTodos());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        useCase.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    // ✅ Endpoint de actualización corregido
    @PutMapping("/update")
    public ResponseEntity<Producto> actualizarProducto(@RequestBody ProductoData productoData) {
        try {
            // Convertir de infraestructura a dominio
            Producto producto = mapper.toProducto(productoData);

            // Llamar al caso de uso
            Producto productoActualizado = useCase.actualizarProducto(producto.getId(), producto);

            // Retornar respuesta exitosa
            return new ResponseEntity<>(productoActualizado, HttpStatus.OK);

        } catch (Exception error) {
            // Si el producto no existe o hay error de negocio
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
