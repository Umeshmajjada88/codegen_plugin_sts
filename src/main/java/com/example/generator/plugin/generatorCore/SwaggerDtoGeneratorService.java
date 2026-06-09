package com.example.generator.plugin.generatorCore;

import com.example.generator.plugin.model.FieldMetadata;
import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.parser.core.models.SwaggerParseResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;


public class SwaggerDtoGeneratorService {

    private final TemplateGeneratorService generator;

    public SwaggerDtoGeneratorService(
            TemplateGeneratorService generator) {

        this.generator = generator;
    }

    public void generateDtosAndTemplates(
            String swaggerPath,
            String modelPackage,
            String targetProjectSrcPath,
            String artifactId) throws Exception {

        // Parse swagger
        SwaggerParseResult result = new OpenAPIParser()
                .readLocation(swaggerPath, null, null);

        OpenAPI openAPI = result.getOpenAPI();

        if (openAPI == null) {

            throw new RuntimeException(
                    "Swagger parsing failed : "
                            + result.getMessages());
        }

        if (openAPI.getComponents() == null
                || openAPI.getComponents().getSchemas() == null) {

            throw new RuntimeException(
                    "No schemas found in swagger.yaml");
        }

        Map<String, Schema> schemas = openAPI.getComponents().getSchemas();

        String basePackage = modelPackage.endsWith(".dto")
                ? modelPackage.substring(
                        0,
                        modelPackage.lastIndexOf(".dto"))
                : modelPackage;

        Path basePath = Paths.get(targetProjectSrcPath);

        createFolders(basePath);

        for (Map.Entry<String, Schema> entry : schemas.entrySet()) {

            String moduleName = entry.getKey()
                    .replaceAll("(?i)DTO$", "");

            Schema<?> schema = entry.getValue();

            List<FieldMetadata> fields = extractFields(schema);

            Map<String, Object> data = new HashMap<>();

            data.put("moduleName", moduleName);

            data.put(
                    "moduleLower",
                    Character.toLowerCase(moduleName.charAt(0))
                            + moduleName.substring(1));

            data.put("basePackage", basePackage);

            data.put("artifactId", artifactId);

            data.put("fields", fields);

            // DTO
            generator.generate(
                    "dto.ftl",
                    data,
                    basePath + "/dto/"
                            + moduleName
                            + "DTO.java");

            // Entity
            generator.generate(
                    "entity.ftl",
                    data,
                    basePath + "/entity/"
                            + moduleName
                            + ".java");

            // Repository
            generator.generate(
                    "repository.ftl",
                    data,
                    basePath + "/repository/"
                            + moduleName
                            + "Repository.java");

            // Service
            generator.generate(
                    "service.ftl",
                    data,
                    basePath + "/service/"
                            + moduleName
                            + "Service.java");

            // Controller
            generator.generate(
                    "controller.ftl",
                    data,
                    basePath + "/controller/"
                            + moduleName
                            + "Controller.java");
        }
    }

    private List<FieldMetadata> extractFields(
            Schema<?> schema) {

        List<FieldMetadata> fields = new ArrayList<>();

        if (schema.getProperties() != null) {

            for (Map.Entry<String, Schema> prop : schema.getProperties().entrySet()) {

                FieldMetadata field = new FieldMetadata();

                field.setFieldName(prop.getKey());

                field.setFieldType(
                        resolveJavaType(prop.getValue()));

                fields.add(field);
            }
        }

        return fields;
    }
    // ─── DTO ────────────────────────────────────────────────────────────────

    private void generateDto(
            Path basePath,
            String basePackage,
            String moduleName,
            Schema<?> schema) throws IOException {

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(basePackage).append(".dto;\n\n");
        sb.append("import lombok.Data;\n");
        sb.append("import lombok.NoArgsConstructor;\n");
        sb.append("import lombok.AllArgsConstructor;\n");
        sb.append("import lombok.Builder;\n\n");
        sb.append("@Data\n");
        sb.append("@NoArgsConstructor\n");
        sb.append("@AllArgsConstructor\n");
        sb.append("@Builder\n");
        sb.append("public class ").append(moduleName).append("DTO {\n\n");
        appendFields(sb, schema);
        sb.append("}\n");

        writeFile(basePath.resolve("dto/" + moduleName + "DTO.java"),
                sb.toString());
    }

    // ─── Entity ─────────────────────────────────────────────────────────────

    private void generateEntity(
            Path basePath,
            String basePackage,
            String moduleName,
            Schema<?> schema) throws IOException {

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(basePackage).append(".entity;\n\n");
        sb.append("import jakarta.persistence.*;\n");
        sb.append("import lombok.Data;\n");
        sb.append("import lombok.NoArgsConstructor;\n");
        sb.append("import lombok.AllArgsConstructor;\n");
        sb.append("import lombok.Builder;\n\n");
        sb.append("@Data\n");
        sb.append("@NoArgsConstructor\n");
        sb.append("@AllArgsConstructor\n");
        sb.append("@Builder\n");
        sb.append("@Entity\n");
        sb.append("@Table(name = \"")
                .append(moduleName.toLowerCase()).append("\")\n");
        sb.append("public class ").append(moduleName).append(" {\n\n");

        if (schema.getProperties() != null) {
            for (Map.Entry<String, Schema> prop : schema.getProperties().entrySet()) {
                String fieldName = prop.getKey();
                String fieldType = resolveJavaType(prop.getValue());
                if (fieldName.equalsIgnoreCase("id")) {
                    sb.append("    @Id\n");
                    sb.append("    @GeneratedValue(strategy = GenerationType.IDENTITY)\n");
                }
                sb.append("    private ").append(fieldType)
                        .append(" ").append(fieldName).append(";\n\n");
            }
        }

        sb.append("}\n");
        writeFile(basePath.resolve("entity/" + moduleName + ".java"),
                sb.toString());
    }

    // ─── Repository ─────────────────────────────────────────────────────────

    private void generateRepository(
            Path basePath,
            String basePackage,
            String moduleName) throws IOException {

        String content = "package " + basePackage + ".repository;\n\n"
                + "import " + basePackage + ".entity." + moduleName + ";\n"
                + "import org.springframework.data.jpa.repository.JpaRepository;\n"
                + "import org.springframework.stereotype.Repository;\n\n"
                + "@Repository\n"
                + "public interface " + moduleName
                + "Repository extends JpaRepository<"
                + moduleName + ", Long> {\n\n"
                + "    // TODO: add custom queries here\n\n"
                + "}\n";

        writeFile(basePath.resolve(
                "repository/" + moduleName + "Repository.java"), content);
    }

    // ─── Service ────────────────────────────────────────────────────────────

    private void generateService(
            Path basePath,
            String basePackage,
            String moduleName) throws IOException {

        String m = moduleName;
        String mLower = Character.toLowerCase(m.charAt(0)) + m.substring(1);

        String content = "package " + basePackage + ".service;\n\n"
                + "import " + basePackage + ".dto." + m + "DTO;\n"
                + "import " + basePackage + ".entity." + m + ";\n"
                + "import " + basePackage + ".repository." + m + "Repository;\n"
                + "import lombok.RequiredArgsConstructor;\n"
                + "import org.springframework.stereotype.Service;\n\n"
                + "import java.util.List;\n\n"
                + "@Service\n"
                + "@RequiredArgsConstructor\n"
                + "public class " + m + "Service {\n\n"
                + "    private final " + m + "Repository " + mLower + "Repository;\n\n"
                + "    public List<" + m + "> getAll() {\n"
                + "        // TODO: implement\n"
                + "        return " + mLower + "Repository.findAll();\n"
                + "    }\n\n"
                + "    public " + m + " getById(Long id) {\n"
                + "        // TODO: implement\n"
                + "        return " + mLower + "Repository.findById(id)\n"
                + "                .orElseThrow(() -> new RuntimeException(\""
                + m + " not found: \" + id));\n"
                + "    }\n\n"
                + "    public " + m + " create(" + m + "DTO dto) {\n"
                + "        // TODO: map DTO to entity and save\n"
                + "        " + m + " entity = new " + m + "();\n"
                + "        return " + mLower + "Repository.save(entity);\n"
                + "    }\n\n"
                + "    public " + m + " update(Long id, " + m + "DTO dto) {\n"
                + "        // TODO: fetch, map and save\n"
                + "        " + m + " entity = getById(id);\n"
                + "        return " + mLower + "Repository.save(entity);\n"
                + "    }\n\n"
                + "    public void delete(Long id) {\n"
                + "        // TODO: implement\n"
                + "        " + mLower + "Repository.deleteById(id);\n"
                + "    }\n\n"
                + "}\n";

        writeFile(basePath.resolve("service/" + m + "Service.java"), content);
    }

    // ─── Controller ─────────────────────────────────────────────────────────

    private void generateController(
            Path basePath,
            String basePackage,
            String moduleName) throws IOException {

        String m = moduleName;
        String mLower = Character.toLowerCase(m.charAt(0)) + m.substring(1);

        String content = "package " + basePackage + ".controller;\n\n"
                + "import " + basePackage + ".dto." + m + "DTO;\n"
                + "import " + basePackage + ".entity." + m + ";\n"
                + "import " + basePackage + ".service." + m + "Service;\n"
                + "import lombok.RequiredArgsConstructor;\n"
                + "import org.springframework.http.ResponseEntity;\n"
                + "import org.springframework.web.bind.annotation.*;\n"
                + "import io.swagger.v3.oas.annotations.Operation;\n"
                + "import io.swagger.v3.oas.annotations.tags.Tag;\n\n"
                + "import java.util.List;\n\n"
                + "@RestController\n"
                + "@RequestMapping(\"/" + mLower + "\")\n"
                + "@RequiredArgsConstructor\n"
                + "@Tag(name = \"" + m + " APIs\")\n"
                + "public class " + m + "Controller {\n\n"
                + "    private final " + m + "Service " + mLower + "Service;\n\n"
                + "    @GetMapping\n"
                + "    @Operation(summary = \"Get all " + m + "s\")\n"
                + "    public ResponseEntity<List<" + m + ">> getAll() {\n"
                + "        // TODO: implement\n"
                + "        return ResponseEntity.ok(" + mLower + "Service.getAll());\n"
                + "    }\n\n"
                + "    @GetMapping(\"/{id}\")\n"
                + "    @Operation(summary = \"Get " + m + " by ID\")\n"
                + "    public ResponseEntity<" + m + "> getById(\n"
                + "            @PathVariable Long id) {\n"
                + "        // TODO: implement\n"
                + "        return ResponseEntity.ok(" + mLower + "Service.getById(id));\n"
                + "    }\n\n"
                + "    @PostMapping\n"
                + "    @Operation(summary = \"Create " + m + "\")\n"
                + "    public ResponseEntity<" + m + "> create(\n"
                + "            @RequestBody " + m + "DTO dto) {\n"
                + "        // TODO: implement\n"
                + "        return ResponseEntity.ok(" + mLower + "Service.create(dto));\n"
                + "    }\n\n"
                + "    @PutMapping(\"/{id}\")\n"
                + "    @Operation(summary = \"Update " + m + "\")\n"
                + "    public ResponseEntity<" + m + "> update(\n"
                + "            @PathVariable Long id,\n"
                + "            @RequestBody " + m + "DTO dto) {\n"
                + "        // TODO: implement\n"
                + "        return ResponseEntity.ok(" + mLower + "Service.update(id, dto));\n"
                + "    }\n\n"
                + "    @DeleteMapping(\"/{id}\")\n"
                + "    @Operation(summary = \"Delete " + m + "\")\n"
                + "    public ResponseEntity<Void> delete(\n"
                + "            @PathVariable Long id) {\n"
                + "        // TODO: implement\n"
                + "        " + mLower + "Service.delete(id);\n"
                + "        return ResponseEntity.noContent().build();\n"
                + "    }\n\n"
                + "}\n";

        writeFile(basePath.resolve(
                "controller/" + m + "Controller.java"), content);
    }

    // ─── Helpers ────────────────────────────────────────────────────────────

    private void appendFields(StringBuilder sb, Schema<?> schema) {
        if (schema.getProperties() != null) {
            for (Map.Entry<String, Schema> prop : schema.getProperties().entrySet()) {
                sb.append("    private ")
                        .append(resolveJavaType(prop.getValue()))
                        .append(" ").append(prop.getKey()).append(";\n");
            }
        }
        sb.append("\n");
    }

    private String resolveJavaType(Schema<?> schema) {
        String type = schema.getType();
        String format = schema.getFormat();
        if (type == null)
            return "Object";
        return switch (type) {
            case "integer" -> "int64".equals(format) ? "Long" : "Integer";
            case "number" -> "float".equals(format) ? "Float" : "Double";
            case "boolean" -> "Boolean";
            case "string" -> switch (format != null ? format : "") {
                case "date" -> "java.time.LocalDate";
                case "date-time" -> "java.time.LocalDateTime";
                case "uuid" -> "java.util.UUID";
                default -> "String";
            };
            case "array" -> {
                String itemType = schema.getItems() != null
                        ? resolveJavaType(schema.getItems())
                        : "Object";
                yield "java.util.List<" + itemType + ">";
            }
            default -> "Object";
        };
    }

    private void createFolders(Path basePath) throws IOException {
        for (String folder : new String[] {
                "dto", "entity", "repository", "service", "controller" }) {
            Files.createDirectories(basePath.resolve(folder));
        }
    }

    private void writeFile(Path path, String content) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content);
        System.out.println("Written: " + path.toAbsolutePath());
    }
}
