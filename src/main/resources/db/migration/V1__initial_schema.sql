-- 1. Users
CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       name VARCHAR(100) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL CHECK (
                           role IN ('CUSTOMER', 'RESTAURANT', 'RIDER', 'ADMIN')
                           ),
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. Restaurants
CREATE TABLE restaurants (
                             id UUID PRIMARY KEY REFERENCES users(id),
                             name VARCHAR(100) NOT NULL,
                             latitude DOUBLE PRECISION NOT NULL,
                             longitude DOUBLE PRECISION NOT NULL
);

-- 3. Riders
CREATE TABLE riders (
                        id UUID PRIMARY KEY REFERENCES users(id),
                        capacity INTEGER NOT NULL DEFAULT 2,
                        active_orders INTEGER NOT NULL DEFAULT 0,
                        CHECK (capacity > 0),
                        CHECK (active_orders >= 0 AND active_orders <= capacity)
);

-- 4. Orders
CREATE TABLE orders (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        customer_id UUID NOT NULL REFERENCES users(id),
                        restaurant_id UUID NOT NULL REFERENCES restaurants(id),
                        rider_id UUID REFERENCES riders(id),

                        status VARCHAR(20) NOT NULL DEFAULT 'PLACED'
                            CHECK (status IN (
                                              'PLACED', 'ACCEPTED', 'READY',
                                              'PICKED_UP', 'DELIVERED', 'CANCELLED'
                                )),

                        total NUMERIC(12, 2) NOT NULL CHECK (total >= 0),
                        payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                            CHECK (payment_status IN ('PENDING', 'PAID', 'FAILED')),

                        delivery_latitude DOUBLE PRECISION NOT NULL,
                        delivery_longitude DOUBLE PRECISION NOT NULL,

                        idempotency_key VARCHAR(255) NOT NULL,
                        request_hash VARCHAR(64) NOT NULL,

                        created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                        updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                        UNIQUE (customer_id, idempotency_key)
);

-- 5. Dispatch offers
CREATE TABLE dispatch_offers (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 order_id UUID NOT NULL REFERENCES orders(id),
                                 rider_id UUID NOT NULL REFERENCES riders(id),

                                 status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                     CHECK (status IN (
                                                       'PENDING', 'ACCEPTED', 'EXPIRED', 'REJECTED'
                                         )),

                                 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                 expires_at TIMESTAMPTZ NOT NULL
                                     DEFAULT (NOW() + INTERVAL '30 seconds')
);

-- Only one pending offer per order
CREATE UNIQUE INDEX uq_pending_offer
    ON dispatch_offers(order_id)
    WHERE status = 'PENDING';

-- Only one accepted offer per order
CREATE UNIQUE INDEX uq_accepted_offer
    ON dispatch_offers(order_id)
    WHERE status = 'ACCEPTED';

-- 6. Payment events
CREATE TABLE payment_events (
                                id VARCHAR(255) PRIMARY KEY,
                                order_id UUID NOT NULL REFERENCES orders(id),
                                event_type VARCHAR(100) NOT NULL,
                                amount NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
                                processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. Asynchronous dispatch queue
CREATE TABLE dispatch_jobs (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               order_id UUID NOT NULL UNIQUE REFERENCES orders(id),

                               status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                   CHECK (status IN (
                                                     'PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'
                                       )),

                               attempts INTEGER NOT NULL DEFAULT 0,
                               available_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               locked_at TIMESTAMPTZ,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Indexes for faster queries
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_restaurant ON orders(restaurant_id);
CREATE INDEX idx_orders_rider ON orders(rider_id);
CREATE INDEX idx_orders_status ON orders(status);

CREATE INDEX idx_offers_rider
    ON dispatch_offers(rider_id, status);

CREATE INDEX idx_offers_expiry
    ON dispatch_offers(status, expires_at);

CREATE INDEX idx_dispatch_jobs
    ON dispatch_jobs(status, available_at);