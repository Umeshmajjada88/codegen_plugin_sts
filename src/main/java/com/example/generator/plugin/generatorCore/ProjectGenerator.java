package com.example.generator.plugin.generatorCore;

import com.example.generator.plugin.model.ModuleMetadata;
import com.example.generator.plugin.model.ProjectMetadata;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjectGenerator {

    private final TemplateGeneratorService generator;

    public ProjectGenerator(
            TemplateGeneratorService generator) {

        this.generator = generator;
    }

    public void generate(
            ProjectMetadata project,
            List<ModuleMetadata> modules,
            String projectRootPath)
            throws Exception {

        String packagePath = project.getBasePackage()
                .replace(".", "/");

        String baseJavaPath = projectRootPath
                + "/src/main/java/"
                + packagePath;

        String resourcePath = projectRootPath
                + "/src/main/resources";

        createFolders(
                baseJavaPath,
                resourcePath);

        for (ModuleMetadata module : modules) {

            Map<String, Object> data = new HashMap<>();

            data.put(
                    "moduleName",
                    module.getModuleName());

            data.put(
                    "moduleLower",
                    Character.toLowerCase(
                            module.getModuleName().charAt(0))
                            + module.getModuleName().substring(1));

            data.put(
                    "basePackage",
                    project.getBasePackage());

            data.put(
                    "fields",
                    module.getFields());

            // Controller
            generator.generate(
                    "controller.ftl",
                    data,
                    baseJavaPath
                            + "/controller/"
                            + module.getModuleName()
                            + "Controller.java");

            // Service
            generator.generate(
                    "service.ftl",
                    data,
                    baseJavaPath
                            + "/service/"
                            + module.getModuleName()
                            + "Service.java");

            // DTO
            generator.generate(
                    "dto.ftl",
                    data,
                    baseJavaPath
                            + "/dto/"
                            + module.getModuleName()
                            + "DTO.java");

            // Entity
            generator.generate(
                    "entity.ftl",
                    data,
                    baseJavaPath
                            + "/entity/"
                            + module.getModuleName()
                            + ".java");

            // Repository
            generator.generate(
                    "repository.ftl",
                    data,
                    baseJavaPath
                            + "/repository/"
                            + module.getModuleName()
                            + "Repository.java");
        }

        generateSwaggerConfig(
                project,
                baseJavaPath);

        generateApplicationProperties(
                project,
                resourcePath);
    }

    private void generateSwaggerConfig(
            ProjectMetadata project,
            String baseJavaPath)
            throws Exception {

        Map<String, Object> commonData = new HashMap<>();

        commonData.put(
                "basePackage",
                project.getBasePackage());

        commonData.put(
                "artifactId",
                project.getArtifactId());

        generator.generate(
                "swagger.ftl",
                commonData,
                baseJavaPath
                        + "/config/SwaggerConfig.java");
    }

    private void generateApplicationProperties(
            ProjectMetadata project,
            String resourcePath)
            throws Exception {

        Map<String, Object> data = new HashMap<>();

        data.put(
                "applicationName",
                project.getBasePackage());

        data.put(
                "port",
                project.getPort());

        generator.generate(
                "applicationProperties.ftl",
                data,
                resourcePath
                        + "/application.properties");
    }

    private void createFolders(
            String baseJavaPath,
            String resourcePath)
            throws Exception {

        Files.createDirectories(
                Paths.get(baseJavaPath + "/controller"));

        Files.createDirectories(
                Paths.get(baseJavaPath + "/service"));

        Files.createDirectories(
                Paths.get(baseJavaPath + "/dto"));

        Files.createDirectories(
                Paths.get(baseJavaPath + "/entity"));

        Files.createDirectories(
                Paths.get(baseJavaPath + "/repository"));

        Files.createDirectories(
                Paths.get(baseJavaPath + "/config"));

        Files.createDirectories(
                Paths.get(resourcePath));
    }
}