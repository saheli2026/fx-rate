package com.anz.fxrate.repository;

import com.anz.fxrate.entity.FxRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FxRateRepository extends JpaRepository<FxRate,Long> {

    Optional<FxRate> findByBaseCurrencyAndTargetCurrency(String base,String target);

}