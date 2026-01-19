package ch.swisspost.cryto_wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class CrytoWalletApplication {
	public static void main(String[] args) {
		SpringApplication.run(CrytoWalletApplication.class, args);
	}
}
