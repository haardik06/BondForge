package com.finance.bondpricingengine.api.config;

import com.finance.bondpricingengine.core.BondPricingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CoreConfig {

    @Bean
    public BondPricingService bondPricingService() {
        return new BondPricingService();
    }
}
