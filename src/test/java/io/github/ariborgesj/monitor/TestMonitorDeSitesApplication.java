package io.github.ariborgesj.monitor;

import org.springframework.boot.SpringApplication;

public class TestMonitorDeSitesApplication {

	public static void main(String[] args) {
		SpringApplication.from(MonitorDeSitesApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
