package com.example.pizza.simulator.kitchen;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.pizza.model.CustomerId;
import com.example.pizza.model.Order;
import com.example.pizza.model.OrderStatus;
import com.example.pizza.model.PizzaOrder;
import com.example.pizza.model.PizzaStatus;
import com.example.pizza.model.Topping;
import com.example.pizza.repository.OrderRepository;
import com.example.pizza.simulator.config.TimeScale;

@ExtendWith(MockitoExtension.class)
class KitchenSchedulerTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-01T12:00:00Z");
    private static final TimeScale TIME_SCALE = TimeScale.SECONDS;

    @Mock
    private OrderRepository orderRepository;

    private KitchenScheduler scheduler;

    @BeforeEach
    void setUp() {
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }

    private KitchenScheduler createScheduler(int cooks) {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneId.of("UTC"));
        return new KitchenScheduler(clock, TIME_SCALE, cooks, orderRepository);
    }

    private PizzaOrder margherita() {
        return new PizzaOrder("Margherita", List.of(Topping.MOZZARELLA), new BigDecimal("8.00"));
    }

    private PizzaOrder pepperoni() {
        return new PizzaOrder("Pepperoni", List.of(Topping.MOZZARELLA, Topping.PEPPERONI), new BigDecimal("9.00"));
    }

    @Test
    void singlePizzaFlowsThroughAllStatuses() {
        scheduler = createScheduler(1);
        PizzaOrder pizza = margherita();
        Order order = new Order(CustomerId.random(), List.of(pizza));

        scheduler.submitOrder(order);

        // Should immediately start constructing
        assertThat(pizza.getStatus()).isEqualTo(PizzaStatus.CONSTRUCTING);
        assertThat(pizza.getConstructionStartedAt()).isNotNull();

        // After 3 seconds (construction time), should be baking
        await().atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertThat(pizza.getStatus()).isEqualTo(PizzaStatus.BAKING);
                    assertThat(pizza.getBakingStartedAt()).isNotNull();
                });

        // After 15 more seconds (baking time), should be done
        await().atMost(20, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertThat(pizza.getStatus()).isEqualTo(PizzaStatus.DONE);
                    assertThat(pizza.getCompletedAt()).isNotNull();
                });
    }

    @Test
    void orderStatusTransitionsFromQueuedToCompleted() {
        scheduler = createScheduler(1);
        PizzaOrder pizza = margherita();
        Order order = new Order(CustomerId.random(), List.of(pizza));

        scheduler.submitOrder(order);

        // Should be IN_PROGRESS once construction starts
        assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        assertThat(order.getPlacedAt()).isNotNull();

        // Should be COMPLETED when pizza is done
        await().atMost(25, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
                    assertThat(order.getCompletedAt()).isNotNull();
                });
    }

    @Test
    void concurrencyLimitedByNumberOfCooks() {
        scheduler = createScheduler(2);

        PizzaOrder pizza1 = margherita();
        PizzaOrder pizza2 = pepperoni();
        PizzaOrder pizza3 = new PizzaOrder("Veggie",
                List.of(Topping.MUSHROOMS, Topping.ONIONS, Topping.PEPPERS),
                new BigDecimal("8.50"));

        Order order = new Order(CustomerId.random(), List.of(pizza1, pizza2, pizza3));
        scheduler.submitOrder(order);

        // With 2 cooks, only 2 pizzas should be constructing immediately
        assertThat(pizza1.getStatus()).isEqualTo(PizzaStatus.CONSTRUCTING);
        assertThat(pizza2.getStatus()).isEqualTo(PizzaStatus.CONSTRUCTING);
        assertThat(pizza3.getStatus()).isEqualTo(PizzaStatus.QUEUED);

        // Third pizza should start constructing after one of the first two finishes
        await().atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() ->
                        assertThat(pizza3.getStatus()).isNotEqualTo(PizzaStatus.QUEUED));
    }

    @Test
    void fifoOrderRespectedAcrossMultipleOrders() {
        scheduler = createScheduler(1);

        PizzaOrder pizza1 = margherita();
        PizzaOrder pizza2 = pepperoni();
        Order order1 = new Order(CustomerId.random(), List.of(pizza1));
        Order order2 = new Order(CustomerId.random(), List.of(pizza2));

        scheduler.submitOrder(order1);
        scheduler.submitOrder(order2);

        // First pizza should be constructing, second should be queued
        assertThat(pizza1.getStatus()).isEqualTo(PizzaStatus.CONSTRUCTING);
        assertThat(pizza2.getStatus()).isEqualTo(PizzaStatus.QUEUED);

        // After first pizza finishes construction, second should start
        await().atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() ->
                        assertThat(pizza2.getStatus()).isEqualTo(PizzaStatus.CONSTRUCTING));
    }

    @Test
    void timestampsAreRecorded() {
        scheduler = createScheduler(1);
        PizzaOrder pizza = margherita();
        Order order = new Order(CustomerId.random(), List.of(pizza));

        scheduler.submitOrder(order);

        assertThat(order.getPlacedAt()).isEqualTo(FIXED_INSTANT);
        assertThat(pizza.getConstructionStartedAt()).isEqualTo(FIXED_INSTANT);

        await().atMost(25, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertThat(pizza.getBakingStartedAt()).isEqualTo(FIXED_INSTANT);
                    assertThat(pizza.getCompletedAt()).isEqualTo(FIXED_INSTANT);
                    assertThat(order.getCompletedAt()).isEqualTo(FIXED_INSTANT);
                });
    }

    @Test
    void orderPersistedViaRepository() {
        scheduler = createScheduler(1);
        PizzaOrder pizza = margherita();
        CustomerId customerId = CustomerId.random();
        Order order = new Order(customerId, List.of(pizza));

        scheduler.submitOrder(order);

        verify(orderRepository).save(order);

        // After completion, should save again
        await().atMost(25, TimeUnit.SECONDS)
                .untilAsserted(() ->
                        verify(orderRepository, atLeastOnce()).save(order));
    }
}
