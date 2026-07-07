package com.musketeers.porttrack.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @Value("${spring.datasource.username}")
    private String databaseUser;

    @Value("${spring.datasource.password}")
    private String databasePassword;

    @Value("${app.storage.access-key}")
    private String storageAccessKey;

    @Value("${app.storage.secret-key}")
    private String storageSecretKey;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> config() {
        return ResponseEntity.ok(Map.of(
                "profile", "local",
                "databaseUser", databaseUser,
                "databasePassword", databasePassword,
                "storageAccessKey", storageAccessKey,
                "storageSecretKey", storageSecretKey,
                "jwtSigningKey", jwtSecret
        ));
    }
}
