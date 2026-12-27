package com.training.orders.controller;

import com.training.orders.model.*;
import com.training.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder create(@Valid @RequestBody CreateOrderRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CustomerOrder> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CustomerOrder findById(@PathVariable long id) {
        return service.findById(id);
    }

    @PatchMapping("/{id}/status")
    public CustomerOrder updateStatus(@PathVariable long id,
                                      @Valid @RequestBody UpdateStatusRequest request) {
        return service.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
