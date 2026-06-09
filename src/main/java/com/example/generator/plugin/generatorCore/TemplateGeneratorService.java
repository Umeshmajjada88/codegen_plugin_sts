package com.example.generator.plugin.generatorCore;

import freemarker.template.Configuration;
import freemarker.template.Template;

import java.io.FileWriter;
import java.util.Map;

public class TemplateGeneratorService {

    private final Configuration configuration;

    public TemplateGeneratorService() throws Exception {

        configuration = new Configuration(
                Configuration.VERSION_2_3_34);

        configuration.setClassLoaderForTemplateLoading(
                getClass().getClassLoader(),
                "templates");
    }

    public void generate(
            String templateName,
            Map<String, Object> data,
            String outputFile)
            throws Exception {

        Template template = configuration.getTemplate(
                templateName);

        try (FileWriter writer = new FileWriter(outputFile)) {

            template.process(
                    data,
                    writer);
        }
    }
}