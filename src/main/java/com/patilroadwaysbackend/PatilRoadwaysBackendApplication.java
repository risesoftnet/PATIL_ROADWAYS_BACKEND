package com.patilroadwaysbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//@OpenAPIDefinition(
//        info = @Info(
//                title = "UMBRELLA project REST API Documentation",
//                description = "UMBRELLA application REST API Documentation",
//                version="v1",
//                contact = @Contact(
//                        name = "Code-crafter",
//                        email = "info@code-crafter.in",
//                        url = "https://code-crafter.in"
//                )
//        ),
//        externalDocs = @ExternalDocumentation(
//                description = "UMBRELLA application REST API Documentation",
//                url = "https://code-crafter.in"
//        )
//)
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@RestController
@CrossOrigin("*")
@EnableScheduling
@EnableAsync
@EnableRetry
public class PatilRoadwaysBackendApplication {

    public static void main(String[] args) { SpringApplication.run(PatilRoadwaysBackendApplication.class, args); }

    @GetMapping("/test")
    public String test(){
        return "Application is running...";
    }

}
