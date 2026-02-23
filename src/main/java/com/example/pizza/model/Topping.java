package com.example.pizza.model;

import java.math.BigDecimal;

public enum Topping {
    MOZZARELLA(new BigDecimal("1.50")),
    PEPPERONI(new BigDecimal("1.50")),
    MUSHROOMS(new BigDecimal("1.50")),
    ONIONS(new BigDecimal("1.50")),
    SAUSAGE(new BigDecimal("1.50")),
    BACON(new BigDecimal("1.50")),
    OLIVES(new BigDecimal("1.50")),
    PEPPERS(new BigDecimal("1.50"));

    private final BigDecimal price;

    Topping(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
