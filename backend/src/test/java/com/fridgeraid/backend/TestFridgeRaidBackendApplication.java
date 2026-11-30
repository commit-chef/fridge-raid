package com.fridgeraid.backend;

import org.springframework.boot.SpringApplication;

public class TestFridgeRaidBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(FridgeRaidBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
