package com.ragheb.kubernetes;

import org.springframework.boot.SpringApplication;

public class TestSpringKubernetesProjectApplication {

    public static void main(String[] args) {
        SpringApplication.from(SpringKubernetesProjectApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
