package com.einvoice.ingest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InvoiceIngestApplication
{

	public static void main(String[] args)
	{
		SpringApplication.run(InvoiceIngestApplication.class, args);
	}

}
