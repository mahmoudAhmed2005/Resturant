package com.restorant_springdemo.restorant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderProductDto {
    @NotNull(message = "product.id.notNull")
    @Positive(message = "product.id.positive")
    private Long productId;

    @NotNull(message = "order.quantity.notNull")
    @Min(value = 1, message = "order.quantity.invalid")
    private Integer quantity;
}
