package com.example.generator.plugin.service;

import org.springframework.web.client.RestClient;

import com.example.generator.plugin.wizard.OpenApiProjectConfig;

public class SpringInitializerService {

    private final RestClient restClient = RestClient.create();

    public byte[] createProject(
        OpenApiProjectConfig config) {

        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("start.spring.io")
                        .path("/starter.zip")
                        .queryParam(
                                "type",
                                "maven-project")
                        .queryParam(
                                "language",
                                "java")
                        .queryParam(
        "bootVersion",
        config.getSpringBootVersion())
                        .queryParam(
                                "groupId",
                                config.getGroupId())
                        .queryParam(
                                "artifactId",
                                config.getArtifactId())
                        .queryParam(
                                "name",
                                config.getProjectName())
                        .queryParam(
                                "packageName",
                                config.getBasePackage())
                        .queryParam(
                                "javaVersion",
                                config.getJavaVersion())
                        .queryParam(
                                "dependencies",
                                config.getDependencies())
                        .build())
                .retrieve()
                .body(byte[].class);
    }
}