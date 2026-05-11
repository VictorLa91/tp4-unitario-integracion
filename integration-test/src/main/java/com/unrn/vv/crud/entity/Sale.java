package com.unrn.vv.crud.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue
    private int id;

    private LocalDate sale_date;
    private double total;
    private String state;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "sale_products", joinColumns = @JoinColumn(name = "sale_id"), inverseJoinColumns = @JoinColumn(name = "product_id"))
    private Set<Product> products;

    public Sale(LocalDate sale_date, double total, String state, Set<Product> products) {
        this.sale_date = sale_date;
        this.total = total;
        this.state = state;
        this.products = products;
    }
}