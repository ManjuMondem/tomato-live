package com.tomato.live.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "riders")
public class Rider {

    @Id
    private UUID id;

    @Column(nullable = false)
    private int capacity = 2;

    @Column(name = "active_orders", nullable = false)
    private int activeOrders = 0;

    public Rider() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getActiveOrders() {
        return activeOrders;
    }

    public void setActiveOrders(int activeOrders) {
        this.activeOrders = activeOrders;
    }
}