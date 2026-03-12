package com.example.demo.service;

import com.example.demo.model.Order;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class OrderService {

    private final List<Order> orders = new ArrayList<>();
    private final AtomicInteger activeOrders = new AtomicInteger(0);

    private final Counter orderCreatedCounter;
    private final Counter orderDeletedCounter;
    private final Timer orderProcessingTimer;

    public OrderService(MeterRegistry registry) {
        this.orderCreatedCounter = Counter.builder("orders.created.total")
                .description("Total number of orders created")
                .tag("service", "order")
                .register(registry);

        this.orderDeletedCounter = Counter.builder("orders.deleted.total")
                .description("Total number of orders deleted")
                .tag("service", "order")
                .register(registry);

        // Gauge: activeOrders referansini tutar, her scrape'te degeri okur
        Gauge.builder("orders.active", activeOrders, AtomicInteger::get)
                .description("Current number of active orders")
                .tag("service", "order")
                .register(registry);

        this.orderProcessingTimer = Timer.builder("orders.processing.duration")
                .description("Time taken to process an order")
                .tag("service", "order")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    public Order createOrder(String product, int quantity, double price) {
        // Timer.record(Supplier<T>) kullan - checked exception firlatmaz
        return orderProcessingTimer.record(() -> doCreate(product, quantity, price));
    }

    private Order doCreate(String product, int quantity, double price) {
        long sleep = (long) (Math.random() * 50);
        try {
            Thread.sleep(sleep);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Order order = new Order(UUID.randomUUID().toString(), product, quantity, price);
        orders.add(order);
        activeOrders.incrementAndGet();
        orderCreatedCounter.increment();
        return order;
    }

    public List<Order> getAllOrders() {
        return List.copyOf(orders);
    }

    public boolean deleteOrder(String id) {
        boolean removed = orders.removeIf(o -> o.id().equals(id));
        if (removed) {
            activeOrders.decrementAndGet();
            orderDeletedCounter.increment();
        }
        return removed;
    }
}
