package com.ecommerce.catalogo.infraestructure.entry_points.DTO;

import com.ecommerce.catalogo.domain.model.ItemCarrito;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor

    public class CarritoRequestDTO {
        private Long usuarioId;          // ID del usuario que viene del microservicio externo
        private ItemCarrito item;        // Producto a agregar o eliminar del carrito
    }

