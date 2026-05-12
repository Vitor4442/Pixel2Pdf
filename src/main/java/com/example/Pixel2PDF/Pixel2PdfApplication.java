package com.example.Pixel2PDF;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

@EnableJms
@SpringBootApplication
public class Pixel2PdfApplication {

	public static void main(String[] args) {
		SpringApplication.run(Pixel2PdfApplication.class, args);
	}

}
