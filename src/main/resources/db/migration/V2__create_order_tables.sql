CREATE TABLE customer_order (
    id            UUID PRIMARY KEY,
    customer_id   UUID NOT NULL,
    status        VARCHAR(20) NOT NULL,
    placed_at     TIMESTAMP WITH TIME ZONE,
    completed_at  TIMESTAMP WITH TIME ZONE,
    version       BIGINT
);

CREATE TABLE pizza_order (
    id                       UUID PRIMARY KEY,
    order_id                 UUID NOT NULL REFERENCES customer_order(id),
    name                     VARCHAR(255) NOT NULL,
    base_price               NUMERIC(10, 2) NOT NULL,
    status                   VARCHAR(20) NOT NULL,
    construction_started_at  TIMESTAMP WITH TIME ZONE,
    baking_started_at        TIMESTAMP WITH TIME ZONE,
    completed_at             TIMESTAMP WITH TIME ZONE,
    version                  BIGINT
);

CREATE TABLE pizza_order_topping (
    pizza_order_id  UUID NOT NULL REFERENCES pizza_order(id),
    topping         VARCHAR(20) NOT NULL
);
