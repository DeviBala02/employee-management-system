package com.protfolio.employeemanagementsystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI employeeManagementOpenAPI(){
        return new OpenAPI()
                .info(new Info()
                                .title("Employee Management System API")
                                .description("Spring Boot + Microservices + Swagger/OpenAPI + Hibernate + MySQL CRUD REST API - protofolio project")
                                .version("v1.0.0")
                                .contact(new Contact().name("Devi Bala").url("https://github.com/DeviBala02/employee-management-system.git"))
                        );
    }
}
