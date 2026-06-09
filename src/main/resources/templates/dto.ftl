package ${basePackage}.dto;

import lombok.Data;

@Data
public class ${moduleName}DTO {

<#list fields as field>
    private ${field.fieldType} ${field.fieldName};

</#list>
}