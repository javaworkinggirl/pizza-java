package com.example.pizza.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "customer_order")
public class Order {

    @Id
    private UUID id;

    @Version
    private Long version;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    private Instant placedAt;
    private Instant completedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PizzaOrder> pizzas = new ArrayList<>();

    protected Order() {
    }

    public Order(CustomerId customerId, List<PizzaOrder> pizzas) {
        this.id = UUID.randomUUID();
        this.customerId = customerId.value();
        this.status = OrderStatus.QUEUED;
        this.pizzas = new ArrayList<>(pizzas);
        for (PizzaOrder pizza : this.pizzas) {
            pizza.setOrder(this);
        }
    }

    public BigDecimal totalPrice() {
        return pizzas.stream()
                .map(PizzaOrder::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isComplete() {
        return pizzas.stream().allMatch(p -> p.getStatus() == PizzaStatus.DONE);
    }

    public UUID getId() {
        return id;
    }

    public CustomerId getCustomerId() {
        return new CustomerId(customerId);
    }

    public List<PizzaOrder> getPizzas() {
        return pizzas;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(Instant placedAt) {
        this.placedAt = placedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
