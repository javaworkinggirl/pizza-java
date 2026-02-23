package com.example.pizza.simulator.kitchen;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.example.pizza.model.Order;
import com.example.pizza.model.OrderStatus;
import com.example.pizza.model.PizzaOrder;
import com.example.pizza.model.PizzaStatus;
import com.example.pizza.repository.OrderRepository;
import com.example.pizza.simulator.config.TimeScale;

@Service
public class KitchenScheduler {

    private final Clock clock;
    private final TimeScale timeScale;
    private final OrderRepository orderRepository;
    private final Semaphore cookSlots;
    private final ScheduledExecutorService executor;
    private final BlockingQueue<PizzaOrder> queue = new LinkedBlockingQueue<>();
    private final Map<UUID, Order> pizzaToOrder = new ConcurrentHashMap<>();

    public KitchenScheduler(Clock clock, TimeScale timeScale, int numberOfCooks, OrderRepository orderRepository) {
        this.clock = clock;
        this.timeScale = timeScale;
        this.orderRepository = orderRepository;
        this.cookSlots = new Semaphore(numberOfCooks);
        this.executor = Executors.newScheduledThreadPool(numberOfCooks + 1);
    }

    public void submitOrder(Order order) {
        order.setPlacedAt(Instant.now(clock));
        order.setStatus(OrderStatus.QUEUED);
        orderRepository.save(order);

        for (PizzaOrder pizza : order.getPizzas()) {
            pizzaToOrder.put(pizza.getId(), order);
            queue.add(pizza);
        }

        processQueue();
    }

    private void processQueue() {
        while (cookSlots.tryAcquire()) {
            PizzaOrder pizza = queue.poll();
            if (pizza == null) {
                cookSlots.release();
                break;
            }
            startConstruction(pizza);
        }
    }

    private void startConstruction(PizzaOrder pizza) {
        pizza.setStatus(PizzaStatus.CONSTRUCTING);
        pizza.setConstructionStartedAt(Instant.now(clock));

        Order order = pizzaToOrder.get(pizza.getId());
        if (order != null && order.getStatus() == OrderStatus.QUEUED) {
            order.setStatus(OrderStatus.IN_PROGRESS);
        }

        long delayMillis = timeScale.duration(3).toMillis();
        executor.schedule(() -> finishConstruction(pizza), delayMillis, TimeUnit.MILLISECONDS);
    }

    private void finishConstruction(PizzaOrder pizza) {
        cookSlots.release();

        pizza.setStatus(PizzaStatus.BAKING);
        pizza.setBakingStartedAt(Instant.now(clock));

        long delayMillis = timeScale.duration(15).toMillis();
        executor.schedule(() -> finishBaking(pizza), delayMillis, TimeUnit.MILLISECONDS);

        processQueue();
    }

    private void finishBaking(PizzaOrder pizza) {
        pizza.setStatus(PizzaStatus.DONE);
        pizza.setCompletedAt(Instant.now(clock));

        Order order = pizzaToOrder.get(pizza.getId());
        if (order != null && order.isComplete()) {
            order.setStatus(OrderStatus.COMPLETED);
            order.setCompletedAt(Instant.now(clock));
            orderRepository.save(order);
        }
    }

    public void shutdown() {
        executor.shutdown();
    }
}
