package com.example.generator.plugin.wizard;

import lombok.Data;

@Data
public class OpenApiProjectConfig {

    private String swaggerPath;

    private String projectName;

    private String artifactId;

    private String groupId;

    private String basePackage;

    private String dependencies;

    private String javaVersion;

    private String springBootVersion;

    private String port;
}