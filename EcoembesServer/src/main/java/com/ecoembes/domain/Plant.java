package com.ecoembes.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Local plant catalog entry. Capacity is owned by the external plant. */
@Entity
@Table(name = "plants")
public class Plant {
    @Id
    private String id;
    private String name;

    protected Plant() {}

    public Plant(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
