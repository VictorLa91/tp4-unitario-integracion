package com.unrn.vv.crud.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue
    private int id;
    private LocalDate date;
    private double total;
    private String state; // pending, paid, completed, canceled

    @ManyToMany
    @JoinTable(name = "sale_products", joinColumns = @JoinColumn(name = "sale_id"), inverseJoinColumns = @JoinColumn(name = "product_id"))
    private List<Product> products;

    public Sale(LocalDate date, double total, String state, List<Product> products) {
        this.date = date;
        this.total = total;
        this.state = state;
        this.products = products;
    }

    // Constructor sin ID (útil para tests)
    public Sale(int id, LocalDate date, double total, String state) {
        this.id = id;
        this.date = date;
        this.total = total;
        this.state = state;
    }
}