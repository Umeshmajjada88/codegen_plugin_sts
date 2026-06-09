package ${basePackage}.repository;

import ${basePackage}.entity.${moduleName};

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ${moduleName}Repository
        extends JpaRepository<
                ${moduleName},
                Long> {

}