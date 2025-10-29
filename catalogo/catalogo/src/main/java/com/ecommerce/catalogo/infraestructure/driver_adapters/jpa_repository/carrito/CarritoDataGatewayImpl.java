package com.ecommerce.catalogo.infraestructure.driver_adapters.jpa_repository.carrito;

import com.ecommerce.catalogo.domain.model.Carrito;
import com.ecommerce.catalogo.domain.model.gateway.CarritoGateway;
import com.ecommerce.catalogo.infraestructure.mapper.MapperCarrito;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class CarritoDataGatewayImpl implements CarritoGateway {

    private final CarritoDataJpaRepository repository;
    private final MapperCarrito mapper;

    @Override
    @Transactional
    public Carrito guardar(Carrito carrito) {
        var entity = mapper.toData(carrito);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Carrito buscarPorUsuarioId(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId)
                .map(mapper::toDomain)
                .orElse(null);
    }

    @Override
    public void eliminarCarrito(Long carritoId) {
        repository.deleteById(carritoId);
    }

    @Override
    @Transactional //Evita inconsistencias si se lanza una excepción durante la venta o guardado.
    public Carrito venta(Long usuarioId) {
        var carritoDataOptional = repository.findByUsuarioId(usuarioId);

        if (carritoDataOptional.isEmpty()) {
            return null;
        }

        var carritoData = carritoDataOptional.get();

        // Calcular total de la venta
        double total = carritoData.getItems().stream()
                .mapToDouble(item -> item.getPrecioUnitario() * item.getCantidad())
                .sum();

        carritoData.setPrecioTotal(total);

        // Guardar el carrito actualizado antes de vaciar
        repository.save(carritoData);

        // Vaciar los ítems del carrito después de la venta
        carritoData.getItems().clear();

        // Persistir el carrito vacío
        var carritoActualizado = repository.save(carritoData);

        return mapper.toDomain(carritoActualizado);
    }
}
