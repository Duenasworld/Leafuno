package com.duenasworld.leafuno.app;

import com.duenasworld.leafuno.application.StartupService;
import org.springframework.boot.SpringApplication;

public class LeafunoServerApplication {

    public static void main(String[] args) {
        var context = SpringApplication.run(LeafunoApplication.class, args);

        context.getBean(StartupService.class).loadAllDataAtStart();
    }
}