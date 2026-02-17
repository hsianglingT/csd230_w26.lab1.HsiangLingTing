package csd230.lab1.controllers;

import csd230.lab1.entities.OrderEntity;
import csd230.lab1.repositories.OrderEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@Tag(name = "Order REST API", description = "JSON API for viewing orders")
@RestController
@RequestMapping("/api/rest/orders")
@CrossOrigin(origins = "*")
public class OrderRestController {

    private final OrderEntityRepository orderRepository;

    public OrderRestController(OrderEntityRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Operation(summary = "Get the newest order as JSON")
    @GetMapping
    public OrderEntity viewOrder() {
        return orderRepository.findAll().stream()
                .max(Comparator.comparing(OrderEntity::getId))
                .orElseThrow(() -> new OrderNotFoundException("No orders found"));
    }

}
