package com.nderitu.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan
public class EcommerceApplication {
    //todo remove prjct pics from backend & host them in online obj storage

	public static void main(String[] args) {
		SpringApplication.run(EcommerceApplication.class, args);
	}

}
