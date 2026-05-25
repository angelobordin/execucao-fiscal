package com.attus.execucaofiscal;

import org.springframework.boot.SpringApplication;

public class TestExecucaoFiscalApplication {

	public static void main(String[] args) {
		SpringApplication.from(ExecucaoFiscalApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
