package com.unrn.vv.crud.service;

import com.unrn.vv.crud.model.Product;
import com.unrn.vv.crud.model.Sale;
import com.unrn.vv.crud.repository.ProductRepository;
import com.unrn.vv.crud.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SaleService {

    @Autowired
    private SaleRepository repository;

    @Autowired
    private ProductRepository productRepository;

    // REQ3: Dar de alta una venta con estado inicial "pending"
    public Sale saveSale(Sale sale) {
        sale.setState("pending");
        return repository.save(sale);
    }

    public Sale updateSaleStatus(int id, String newState) {
        Sale existingSale = repository.findById(id).orElse(null);
        if (existingSale != null) {
            existingSale.setState(newState);
            return repository.save(existingSale);
        }
        return null;
    }

    public List<Sale> getSales() {
        return repository.findAll();
    }

    public Sale getSaleById(int id) {
        return repository.findById(id).orElse(null);
    }

    public Sale confirmSale(int saleId) {
        Sale sale = repository.findById(saleId).orElse(null);

        if (sale != null && ("pending".equals(sale.getState()) || "paid".equals(sale.getState()))) {
            for (Product p : sale.getProducts()) {
                if (p.getQuantity() > 0) {
                    p.setQuantity(p.getQuantity() - 1);
                    productRepository.save(p); // Guardamos la actualización del stock
                } else {
                    throw new RuntimeException("Stock insuficiente para el producto: " + p.getName());
                }
            }
            sale.setState("completed");

            return repository.save(sale);
        }
        return null;
    }

}