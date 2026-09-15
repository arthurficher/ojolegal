package com.mabart.ojolegal.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Punto de entrada informativo. La API real vive bajo /api/v1.
 */
@RestController
public class RootController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("application", "ojolegal");
        body.put("status", "UP");
        body.put("message", "API REST activa. Usa los endpoints bajo /api/v1.");
        body.put("endpoints", Map.of(
                "upload", "POST /api/v1/documents/upload",
                "query", "POST /api/v1/queries"
        ));
        return ResponseEntity.ok(body);
    }
}
