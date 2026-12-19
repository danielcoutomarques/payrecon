package com.danielmarques.payrecon;

import org.springframework.boot.SpringApplication;

public class TestPayreconApplication {

	public static void main(String[] args) {
		SpringApplication.from(PayreconApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
