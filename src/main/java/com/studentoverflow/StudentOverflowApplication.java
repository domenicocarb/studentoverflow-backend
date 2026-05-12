package com.studentoverflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication racchiude tre annotazioni in una:
// @Configuration        → questa classe può definire bean Spring
// @EnableAutoConfiguration → Spring configura automaticamente
//                            tutto ciò che trova nel classpath
//                            (es. trova MySQL → configura DataSource)
// @ComponentScan        → scansiona tutti i package sotto com.studentoverflow
//                         e registra @Service, @Repository, @Controller ecc.
@SpringBootApplication
public class StudentOverflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentOverflowApplication.class, args);
    }
}