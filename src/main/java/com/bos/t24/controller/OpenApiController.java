package com.bos.t24.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@RestController
public class OpenApiController {

    @Value("classpath:/static/openapi.yaml")
    private Resource openApiYaml;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final YAMLMapper yamlMapper = YAMLMapper.builder().build();

    @GetMapping(value = "/v3/api-docs", produces = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<String> openApiJson() throws IOException {

        String yaml;

        try (InputStream is = openApiYaml.getInputStream()) {
            yaml = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        String baseUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .build()
                .toUriString();

        yaml = yaml.replace("${SERVER_URL}", baseUrl);

        JsonNode root = yamlMapper.readTree(yaml);

        String json = jsonMapper.writeValueAsString(root);

        return ResponseEntity.ok(json);
    }
}
