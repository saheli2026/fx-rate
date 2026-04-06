package com.anz.fxrate.scheduler;

import com.anz.fxrate.service.FxRateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FxRateScheduler {

    private static final Logger log = LoggerFactory.getLogger(FxRateScheduler.class);

    private final FxRateService service;

    public FxRateScheduler(FxRateService service) {
        this.service = service;
    }

    @Scheduled(fixedRateString = "${fx.scheduler.rate:3600000}")
    public void refreshAllRates(){

        log.info("Starting FX bulk refresh...");

        List<String> baseCurrencies = List.of("USD", "EUR");

        for(String base : baseCurrencies){
            try {
                service.refreshRatesByBase(base);
                log.info("Refreshed all rates for base: {}", base);
            } catch (Exception ex){
                log.error("Failed to refresh base: {}", base, ex);
            }
        }

        log.info("FX bulk refresh completed.");
    }
}