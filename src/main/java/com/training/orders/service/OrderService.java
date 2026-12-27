package com.training.orders.service;

import com.training.orders.model.*;
import com.training.orders.repository.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public CustomerOrder create(CreateOrderRequest request) {
        return repository.save(new CustomerOrder(request.customerName(),
                request.productName(), request.quantity(), request.unitPrice()));
    }

    public List<CustomerOrder> findAll() {
        return repository.findAll(Sort.by("id"));
    }

    public CustomerOrder findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    public CustomerOrder updateStatus(long id, OrderStatus status) {
        CustomerOrder order = findById(id);
        order.setStatus(status);
        return repository.save(order);
    }

    public void delete(long id) {
        repository.delete(findById(id));
    }
}
