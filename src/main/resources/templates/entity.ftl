package ${basePackage}.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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