package com.ashish.notebookmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan("com.ashish.notebookmanager.entities")
public class NotebookmanagerApplication {
	public static void main(String[] args) {
		SpringApplication.run(NotebookmanagerApplication.class, args);
	}
}
