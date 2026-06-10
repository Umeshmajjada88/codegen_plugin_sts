package ${basePackage}.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class ${moduleName} {

<#list fields as field>

<#if field.fieldName == "id">
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
</#if>
private ${field.fieldType} ${field.fieldName};

</#list>
}