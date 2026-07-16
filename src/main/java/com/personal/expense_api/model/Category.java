package com.personal.expense_api.model;

import java.time.LocalDateTime;
import java.time.ZoneId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "is_default", nullable = false)
    private boolean defaultCategory = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Category() {}

    public Category(String name, boolean defaultCategory) {
        this.name = name;
        this.defaultCategory = defaultCategory;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now(ZoneId.systemDefault());
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setName(String name) { this.name = name; }
    public boolean isDefaultCategory() { return defaultCategory; }
    public void setDefaultCategory(boolean defaultCategory) { this.defaultCategory = defaultCategory; }
    
}