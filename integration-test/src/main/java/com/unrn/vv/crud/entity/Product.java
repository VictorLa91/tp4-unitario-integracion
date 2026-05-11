package com.unrn.vv.crud.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import javax.persistence.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue
    private int id;

    private String name;
    private int quantity;
    private double price;

    @ManyToMany(mappedBy = "products")
    private Set<Sale> sales;

    @ManyToOne
    @JoinColumn(name = "provider_id")
    private Provider provider;

    public Product(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
}