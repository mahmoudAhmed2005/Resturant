package com.restorant_springdemo.restorant.mapper;

import com.restorant_springdemo.restorant.dto.OrderDto;
import com.restorant_springdemo.restorant.dto.OrderProductDto;
import com.restorant_springdemo.restorant.model.Order;
import com.restorant_springdemo.restorant.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "products", ignore = true)
    @Mapping(target = "user", ignore = true)
    Order toEntity(OrderDto orderDto);

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "products", target = "products")
    OrderDto toDto(Order order);

    List<OrderDto> toDtoList(List<Order> orders);

    default List<OrderProductDto> mapProducts(List<Product> products) {

        if (products == null) {
            return null;
        }

        return products.stream()

                .collect(Collectors.groupingBy(
                        Product::getId,
                        Collectors.counting()
                ))

                .entrySet()
                .stream()

                .map(entry -> new OrderProductDto(
                        entry.getKey(),
                        entry.getValue().intValue()
                ))

                .collect(Collectors.toList());
    }

}