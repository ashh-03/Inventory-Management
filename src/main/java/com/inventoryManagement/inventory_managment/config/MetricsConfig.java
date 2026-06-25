package com.inventoryManagement.inventory_managment.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter productCreatedCounter(
            MeterRegistry meterRegistry
    ) {

        return Counter.builder(
                        "products_created_total"
                )
                .description(
                        "Total products created"
                )
                .register(meterRegistry);
    }

    @Bean
    public AtomicInteger totalInventory() {
        return new AtomicInteger(0);
    }

    @Bean
    public Gauge inventoryGauge(
            MeterRegistry meterRegistry,
            AtomicInteger totalInventory
    ) {

        return Gauge.builder(
                        "inventory_total_quantity",
                        totalInventory,
                        AtomicInteger::get
                )
                .description("Total inventory quantity")
                .register(meterRegistry);
    }
}