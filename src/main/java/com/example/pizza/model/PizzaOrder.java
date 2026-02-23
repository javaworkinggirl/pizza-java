package com.example.pizza.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "pizza_order")
public class PizzaOrder {

    @Id
    private UUID id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(nullable = false)
    private String name;

    @Column(name = "base_price", nullable = false)
    private BigDecimal basePrice;

    @ElementCollection
    @CollectionTable(name = "pizza_order_topping", joinColumns = @JoinColumn(name = "pizza_order_id"))
    @Column(name = "topping")
    @Enumerated(EnumType.STRING)
    private List<Topping> toppings = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PizzaStatus status;

    private Instant constructionStartedAt;
    private Instant bakingStartedAt;
    private Instant completedAt;

    protected PizzaOrder() {
    }

    public PizzaOrder(String name, List<Topping> toppings, BigDecimal basePrice) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.toppings = new ArrayList<>(toppings);
        this.basePrice = basePrice;
        this.status = PizzaStatus.QUEUED;
    }

    public BigDecimal totalPrice() {
        BigDecimal toppingTotal = toppings.stream()
                .map(Topping::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return basePrice.add(toppingTotal);
    }

    public UUID getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public String getName() {
        return name;
    }

    public List<Topping> getToppings() {
        return toppings;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public PizzaStatus getStatus() {
        return status;
    }

    public void setStatus(PizzaStatus status) {
        this.status = status;
    }

    public Instant getConstructionStartedAt() {
        return constructionStartedAt;
    }

    public void setConstructionStartedAt(Instant constructionStartedAt) {
        this.constructionStartedAt = constructionStartedAt;
    }

    public Instant getBakingStartedAt() {
        return bakingStartedAt;
    }

    public void setBakingStartedAt(Instant bakingStartedAt) {
        this.bakingStartedAt = bakingStartedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }
}
