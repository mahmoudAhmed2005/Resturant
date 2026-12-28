package com.restorant_springdemo.restorant.service.impl;

import com.restorant_springdemo.restorant.dto.OrderDto;
import com.restorant_springdemo.restorant.dto.OrderProductDto;
import com.restorant_springdemo.restorant.exception.SystemException;
import com.restorant_springdemo.restorant.mapper.OrderMapper;
import com.restorant_springdemo.restorant.model.Order;
import com.restorant_springdemo.restorant.model.Product;
import com.restorant_springdemo.restorant.model.User;
import com.restorant_springdemo.restorant.repo.OrderRepo;
import com.restorant_springdemo.restorant.repo.ProductRepo;
import com.restorant_springdemo.restorant.repo.UserRepo;
import com.restorant_springdemo.restorant.service.OrderService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class OrderServiceImpl implements OrderService {

    private OrderRepo orderRepo;
    private ProductRepo productRepo;
    private UserRepo userRepo;
    private OrderMapper orderMapper;

    @Autowired
    public OrderServiceImpl(OrderRepo orderRepo,
                            ProductRepo productRepo,
                            UserRepo userRepo,
                            OrderMapper orderMapper) {

        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.orderMapper = orderMapper;
    }

    @Override
    @Transactional
    public OrderDto saveOrder(OrderDto orderDto) {

        // Check Authentication
        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required");
        }

        // Get Current User
        String username = authentication.getName();

        User user = userRepo.findByUsername(username)
                .orElseThrow(() ->
                        new SystemException("user.notFound"));

        // Validate Order ID
        if (Objects.nonNull(orderDto.getId())) {

            throw new SystemException("order.id.mustBeNull");
        }

        // Validate Products
        if (Objects.isNull(orderDto.getProducts())
                || orderDto.getProducts().isEmpty()) {

            throw new SystemException("order.products.notEmpty");
        }

        List<Product> products = new ArrayList<>();

        BigDecimal totalPrice = BigDecimal.ZERO;

        int totalNumber = 0;

        // Calculate Products Price and Quantity
        for (OrderProductDto orderProduct : orderDto.getProducts()) {

            if (Objects.isNull(orderProduct)
                    || Objects.isNull(orderProduct.getProductId())) {

                throw new SystemException("product.id.notNull");
            }

            if (orderProduct.getProductId() <= 0) {

                throw new SystemException("product.id.positive");
            }

            if (Objects.isNull(orderProduct.getQuantity())) {

                throw new SystemException("order.quantity.notNull");
            }

            if (orderProduct.getQuantity() <= 0) {

                throw new SystemException("order.quantity.invalid");
            }

            // Get Product From Database
            Product product = productRepo
                    .findById(orderProduct.getProductId())
                    .orElseThrow(() ->
                            new SystemException("product.notFound"));

            int quantity = orderProduct.getQuantity();

            // Limit Total Order Quantity
            if (quantity > 1000 - totalNumber) {

                throw new SystemException("order.quantity.limit");
            }

            // Calculate Total Number
            totalNumber += quantity;

            // Calculate Total Price
            totalPrice = totalPrice.add(
                    BigDecimal.valueOf(product.getPrice())
                            .multiply(BigDecimal.valueOf(quantity))
            );

            // Add Product According To Quantity
            for (int i = 0; i < quantity; i++) {

                products.add(product);
            }
        }

        // Validate Total Number
        if (Objects.isNull(orderDto.getTotalNumber())
                || orderDto.getTotalNumber() != totalNumber) {

            throw new SystemException("order.totalNumber.invalid");
        }

        // Validate Total Price
        if (Objects.isNull(orderDto.getTotalPrice())
                || orderDto.getTotalPrice().compareTo(totalPrice) != 0) {

            throw new SystemException("order.totalPrice.invalid");
        }

        // Create Order Entity
        Order order = orderMapper.toEntity(orderDto);

        order.setProducts(products);
        order.setTotalPrice(totalPrice);
        order.setTotalNumber(totalNumber);
        order.setCode(null);
        order.setUser(user);

        // Save Order
        Order savedOrder = orderRepo.save(order);

        // Generate Order Code
        savedOrder.setCode("RES-" + savedOrder.getId());

        return orderMapper.toDto(savedOrder);
    }

}