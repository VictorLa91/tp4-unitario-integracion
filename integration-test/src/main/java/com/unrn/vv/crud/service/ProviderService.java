package com.unrn.vv.crud.service;

import com.unrn.vv.crud.entity.Provider;
import com.unrn.vv.crud.repository.ProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProviderService {

    @Autowired
    private ProviderRepository providerRepository;

    public Provider save(Provider provider) {
        return providerRepository.save(provider);
    }
}