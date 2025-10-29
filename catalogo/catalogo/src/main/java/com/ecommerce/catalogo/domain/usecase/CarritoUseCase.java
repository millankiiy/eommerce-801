package com.ecommerce.catalogo.domain.usecase;

import com.ecommerce.catalogo.domain.exception.ProductoNoEncontradoException;
import com.ecommerce.catalogo.domain.exception.StockInsuficienteException;
import com.ecommerce.catalogo.domain.exception.UsuarioNoEncontradoException;
import com.ecommerce.catalogo.domain.model.Carrito;
import com.ecommerce.catalogo.domain.model.ItemCarrito;
import com.ecommerce.catalogo.domain.model.Producto;
import com.ecommerce.catalogo.domain.model.gateway.CarritoGateway;
import com.ecommerce.catalogo.domain.model.gateway.UsuarioGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class CarritoUseCase {

    private final CarritoGateway carritoGateway;
    private final ProductoUseCase productoUseCase;
    private final UsuarioGateway usuarioGateway;


    public Carrito agregarProductoAlCarrito(Long usuarioId, ItemCarrito itemCarrito) {

        if (!usuarioGateway.usuarioExiste(usuarioId)) {
            throw new UsuarioNoEncontradoException("Usuario no encontrado con ID: " + usuarioId);
        }

        // Excepcion si el producto no existe
        Producto producto;
        try {
            producto = productoUseCase.obtenerProducto(itemCarrito.getProductoId());
            if (producto == null) {
                throw new ProductoNoEncontradoException("El producto con ID " + itemCarrito.getProductoId() + " no existe");
            }
        } catch (RuntimeException e) {
            throw new ProductoNoEncontradoException("El producto con ID " + itemCarrito.getProductoId() + " no existe");
        }

        itemCarrito.setNombreProducto(producto.getNombre());
        itemCarrito.setPrecioUnitario(producto.getPrecio());
        itemCarrito.setSubtotal(producto.getPrecio() * itemCarrito.getCantidad());

        Carrito carrito = carritoGateway.buscarPorUsuarioId(usuarioId);

        if (carrito == null) {
            carrito = new Carrito();
            carrito.setUsuarioId(usuarioId);
            carrito.setItems(new ArrayList<>());
        }

        Optional<ItemCarrito> existente = carrito.getItems()
                .stream()
                .filter(itemCarrito1 -> itemCarrito1.getProductoId().equals(itemCarrito.getProductoId()))
                .findFirst();

        if (existente.isPresent()) {
            ItemCarrito itemExistente = existente.get();
            itemExistente.setCantidad(itemExistente.getCantidad() + itemCarrito.getCantidad());
            itemExistente.setSubtotal(itemExistente.getPrecioUnitario() * itemExistente.getCantidad());
        } else {
            carrito.getItems().add(itemCarrito);
        }

        double total = carrito.getItems().stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();

        carrito.setPrecioTotal(total);

        return carritoGateway.guardar(carrito);
    }

    public Carrito verCarrito(Long usuarioId) {
        return carritoGateway.buscarPorUsuarioId(usuarioId);
    }

    public void vaciarCarrito(Long carritoId) {
        carritoGateway.eliminarCarrito(carritoId);
    }

    public Carrito eliminarProductoDelCarrito(Long usuarioId, Long productoId) {
        Carrito carrito = carritoGateway.buscarPorUsuarioId(usuarioId);

        if (carrito == null) {
            throw new RuntimeException("Carrito no encontrado para el usuario ID: " + usuarioId);
        }

        List<ItemCarrito> itemsFiltrados = carrito.getItems()
                .stream()
                .filter(item -> !item.getProductoId().equals(productoId))
                .collect(Collectors.toList());

        carrito.setItems(itemsFiltrados);

        double total = itemsFiltrados.stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();

        carrito.setPrecioTotal(total);

        return carritoGateway.guardar(carrito);
    }

    public Carrito venta(Long usuarioId) {
        Carrito carrito = carritoGateway.buscarPorUsuarioId(usuarioId);

        if (carrito == null) {
            throw new RuntimeException("No existe un carrito para el usuario con ID: " + usuarioId);
        }

        if (carrito.getItems() == null ) {
            throw new RuntimeException("El carrito está vacío, no se puede realizar la venta.");
        }

        double total = 0.0;

        // ✅ Verificar stock y actualizar productos
        for (ItemCarrito item : carrito.getItems()) {
            Producto producto = productoUseCase.obtenerProducto(item.getProductoId());

            if (producto.getStock() == 0) {
                throw new StockInsuficienteException("El producto '" + producto.getNombre() + "' no tiene stock disponible.");
            }

            if (producto.getStock() < item.getCantidad()) {
                throw new StockInsuficienteException("Stock insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + producto.getStock()
                        + ", solicitado: " + item.getCantidad());
            }

            // Restar del stock y actualizar
            producto.setStock(producto.getStock() - item.getCantidad());
            productoUseCase.actualizarProducto(producto.getId(), producto);

            total += item.getSubtotal();  //sumar al total el subtotal de cada producto del carrito
        }

        carrito.setPrecioTotal(total);

        // ✅ Eliminar el carrito después de finalizar la venta
        carritoGateway.eliminarCarrito(carrito.getId());

        // ✅ Retornar el carrito con información de la venta antes de eliminarlo
        return carrito;
    }


}
