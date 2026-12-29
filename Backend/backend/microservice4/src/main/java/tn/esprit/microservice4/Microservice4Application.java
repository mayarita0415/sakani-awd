
package tn.esprit.microservice4;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "tn.esprit.microservice4.clients")
public class Microservice4Application {

    public static void main(String[] args) {
        SpringApplication.run(Microservice4Application.class, args);
    }
}
