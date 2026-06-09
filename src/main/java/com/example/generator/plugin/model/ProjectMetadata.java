package com.example.generator.plugin.model;

import lombok.Data;

@Data
public class ProjectMetadata {

    private String applicationName;

    private String artifactId;

    private String port;

    private String basePackage;
}