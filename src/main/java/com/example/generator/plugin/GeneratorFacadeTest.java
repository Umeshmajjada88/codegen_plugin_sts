package com.example.generator.plugin;

import com.example.generator.plugin.service.GeneratorFacade;
import com.example.generator.plugin.wizard.OpenApiProjectConfig;

public class GeneratorFacadeTest {

        public static void main(String[] args)
                        throws Exception {

                OpenApiProjectConfig config = new OpenApiProjectConfig();

                config.setSwaggerPath(
                                "src/main/resources/swagger.yaml");

                config.setProjectName(
                                "Employee Service");

                config.setArtifactId(
                                "employee-service");

                config.setGroupId(
                                "com.example");

                config.setBasePackage(
                                "com.example.employee");

                config.setDependencies(
                                "web,data-jpa,lombok");

                config.setJavaVersion(
                                "21");

                config.setSpringBootVersion(
                                "3.5.0");

                config.setPort(
                                "8080");

                GeneratorFacade facade = new GeneratorFacade();

                facade.generate(
                                config);
        }
}