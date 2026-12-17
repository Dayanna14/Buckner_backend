package pe.edu.upc.buckner_backend;

import org.springframework.scheduling.annotation.EnableScheduling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class BucknerBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BucknerBackendApplication.class, args);
    }

}
