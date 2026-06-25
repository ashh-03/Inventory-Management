package com.inventoryManagement.inventory_managment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
//@EnableJpaAuditing ---> gives problem in running controller testing...so moved this annotation to jpaConfig file
@EnableCaching
public class InventoryManagmentApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryManagmentApplication.class, args);
	}

}
