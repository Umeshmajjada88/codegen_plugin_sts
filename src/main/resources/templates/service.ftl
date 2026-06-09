package ${basePackage}.service;

import ${basePackage}.repository.${moduleName}Repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ${moduleName}Service {

    private final
    ${moduleName}Repository repository;

}