package com.anz.fxrate.service;

import com.anz.fxrate.dto.ExchangeRateResponse;
import com.anz.fxrate.entity.FxRate;
import com.anz.fxrate.repository.FxRateRepository;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class FxRateService {

    private final FxRateRepository repository;
    private final RestTemplate restTemplate;

    public FxRateService(FxRateRepository repository,
                         RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    @Cacheable(value = "rates", key = "#from + '-' + #to")
    public FxRate getFxRate(String from, String to){

        System.out.println("Checking DB...");

        return repository
                .findByBaseCurrencyAndTargetCurrency(from,to)
                .orElseGet(() -> fetchFromExternalApi(from, to));
    }

    private FxRate fetchFromExternalApi(String from, String to){

        System.out.println("Calling External API...");

        String url = "https://api.exchangerate-api.com/v4/latest/" + from;

        ExchangeRateResponse response =
                restTemplate.getForObject(url, ExchangeRateResponse.class);

        if(response == null || response.getRates() == null){
            throw new RuntimeException("Failed to fetch rates from API");
        }

        Double rate = response.getRates().get(to);

        if(rate == null){
            throw new RuntimeException("Invalid currency pair");
        }

        FxRate fxRate = new FxRate();
        fxRate.setBaseCurrency(from);
        fxRate.setTargetCurrency(to);
        fxRate.setRate(rate);

        return repository.save(fxRate);
    }

    @CacheEvict(value = "rates", key = "#rate.baseCurrency + '-' + #rate.targetCurrency")
    public FxRate saveRate(FxRate rate){
        return repository.save(rate);
    }
    @CacheEvict(value = "rates", allEntries = true)
    public void refreshRatesByBase(String base){

        System.out.println("Refreshing rates for base: " + base);

        String url = "https://api.exchangerate-api.com/v4/latest/" + base;

        ExchangeRateResponse response =
                restTemplate.getForObject(url, ExchangeRateResponse.class);

        if(response == null || response.getRates() == null){
            throw new RuntimeException("API failed");
        }

        response.getRates().forEach((target, rate) -> {

            FxRate fxRate = repository
                    .findByBaseCurrencyAndTargetCurrency(base, target)
                    .orElseGet(FxRate::new);

            fxRate.setBaseCurrency(base);
            fxRate.setTargetCurrency(target);
            fxRate.setRate(rate);

            repository.save(fxRate);
        });
    }
}