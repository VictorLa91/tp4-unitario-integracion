package com.unrn.vv.crud.service;

import com.unrn.vv.crud.entity.Product;
import com.unrn.vv.crud.entity.Sale;
import com.unrn.vv.crud.repository.ProductRepository;
import com.unrn.vv.crud.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductRepository productRepository; // Lo inyectamos para poder descontar el stock

    public Sale saveSale(Sale sale) {
        // REQ3: Si la venta es nueva (no tiene ID en la base de datos), nace sí o sí
        // como "pending"
        if (sale.getId() == 0 || sale.getState() == null) {
            sale.setState("pending");
        }
        return saleRepository.save(sale);
    }

    public Sale updateSaleStatus(int saleId, String newStatus) {
        Sale existingSale = saleRepository.findById(saleId).orElse(null);

        if (existingSale != null) {
            existingSale.setState(newStatus);

            // REQ1: Lógica de negocio para descontar stock si se paga la venta
            if (newStatus.equals("paid") || newStatus.equals("completed")) {
                if (existingSale.getProducts() != null) {
                    for (Product p : existingSale.getProducts()) {
                        // Buscamos el producto actualizado en la BD
                        Product dbProduct = productRepository.findById(p.getId()).orElse(null);
                        if (dbProduct != null && dbProduct.getQuantity() > 0) {
                            // Descontamos 1 del stock
                            dbProduct.setQuantity(dbProduct.getQuantity() - 1);
                            productRepository.save(dbProduct);
                        }
                    }
                }
            }
            return saleRepository.save(existingSale);
        }
        return null;
    }
}