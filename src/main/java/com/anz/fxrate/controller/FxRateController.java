package com.anz.fxrate.controller;

import com.anz.fxrate.entity.FxRate;
import com.anz.fxrate.service.FxRateService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rates")
public class FxRateController {

    private final FxRateService service;

    public FxRateController(FxRateService service) {
        this.service = service;
    }

    @PostMapping
    public FxRate createRate(@RequestBody FxRate rate){
        return service.saveRate(rate);
    }

    @GetMapping
    public FxRate getRate(@RequestParam String from,
                          @RequestParam String to){

        return service.getFxRate(from,to);
    }
}