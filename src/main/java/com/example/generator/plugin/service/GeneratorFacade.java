package com.example.generator.plugin.service;

import com.example.generator.plugin.generatorCore.SwaggerDtoGeneratorService;
import com.example.generator.plugin.generatorCore.TemplateGeneratorService;
import com.example.generator.plugin.util.WorkspaceManager;
import com.example.generator.plugin.util.ZipUtil;
import com.example.generator.plugin.wizard.OpenApiProjectConfig;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;

import java.nio.file.Path;

public class GeneratorFacade {

    public void generate(
            OpenApiProjectConfig config)
            throws Exception {

        // Parse Swagger

        OpenAPI openAPI = new OpenAPIV3Parser()
                .read(
                        config.getSwaggerPath());

        if (openAPI == null) {

            throw new RuntimeException(
                    "Unable to parse OpenAPI");
        }

        System.out.println(
                "ArtifactId = "
                        + config.getArtifactId());

        // Download Spring Boot Project

        SpringInitializerService initializer = new SpringInitializerService();

        byte[] zip = initializer.createProject(
                config);

        // Create Workspace

        WorkspaceManager workspaceManager = new WorkspaceManager();

        Path projectPath = workspaceManager.createWorkspace(
                config.getArtifactId());

        // Extract ZIP

        ZipUtil zipUtil = new ZipUtil();

        zipUtil.extract(
                zip,
                projectPath);

        System.out.println(
                "Project Extracted At : "
                        + projectPath);

        // Generate DTO / Entity / Repository / Service / Controller

        TemplateGeneratorService templateService = new TemplateGeneratorService();

        SwaggerDtoGeneratorService swaggerGenerator = new SwaggerDtoGeneratorService(
                templateService);

        swaggerGenerator.generateDtosAndTemplates(
                config.getSwaggerPath(),
                config.getBasePackage(),
                projectPath
                        + "/src/main/java/"
                        + config.getBasePackage()
                                .replace(".", "/"),
                config.getArtifactId());

        System.out.println(
                "Code Generation Completed");
    }
}