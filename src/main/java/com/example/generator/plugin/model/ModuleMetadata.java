package com.example.generator.plugin.model;


import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class ModuleMetadata {

    private String moduleName;

    private List<FieldMetadata> fields = new ArrayList<>();
}
