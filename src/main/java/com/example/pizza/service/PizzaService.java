package com.example.pizza.service;

import com.example.pizza.model.Pizza;
import com.example.pizza.repository.PizzaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PizzaService {

    private final PizzaRepository pizzaRepository;

    public PizzaService(PizzaRepository pizzaRepository) {
        this.pizzaRepository = pizzaRepository;
    }

    public List<Pizza> findAll() {
        return pizzaRepository.findAll();
    }

    public Optional<Pizza> findById(Long id) {
        return pizzaRepository.findById(id);
    }

    public Pizza save(Pizza pizza) {
        return pizzaRepository.save(pizza);
    }

    public Optional<Pizza> update(Long id, Pizza pizza) {
        return pizzaRepository.findById(id).map(existing -> {
            existing.setName(pizza.getName());
            existing.setDescription(pizza.getDescription());
            existing.setPrice(pizza.getPrice());
            existing.setToppings(pizza.getToppings());
            return pizzaRepository.save(existing);
        });
    }

    public boolean deleteById(Long id) {
        if (pizzaRepository.existsById(id)) {
            pizzaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
