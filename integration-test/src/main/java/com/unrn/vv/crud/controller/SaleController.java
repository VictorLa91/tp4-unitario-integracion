package com.unrn.vv.crud.controller;

import com.unrn.vv.crud.entity.Sale;
import com.unrn.vv.crud.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sales")
public class SaleController {

    @Autowired
    private SaleService service;

    @PostMapping
    public ResponseEntity<Sale> addSale(@RequestBody Sale sale) {
        return new ResponseEntity<>(service.saveSale(sale), HttpStatus.CREATED);
    }
}