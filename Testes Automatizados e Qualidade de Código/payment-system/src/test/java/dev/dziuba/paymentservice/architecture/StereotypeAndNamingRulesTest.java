package dev.dziuba.paymentservice.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

public class StereotypeAndNamingRulesTest {

    private final JavaClasses javaClasses = new ClassFileImporter().importPackages("dev.dziuba.paymentservice");

    @Test
    void controllerTest(){
        ArchRule rule = ArchRuleDefinition.classes()
                .that().areAnnotatedWith(RestController.class)
                .should().resideInAnyPackage("..controller..")
                .andShould().haveSimpleNameContaining("Controller");

        rule.check(javaClasses);
    }

    @Test
    void serviceTest(){
        ArchRule rule = ArchRuleDefinition.classes()
                .that().areAnnotatedWith(Service.class)
                .should().resideInAnyPackage("..service..")
                .andShould().haveSimpleNameContaining("Service");

        rule.check(javaClasses);
    }

    @Test
    void repositoryTest(){
        ArchRule rule = ArchRuleDefinition.classes()
                .that().areAnnotatedWith(Repository.class)
                .should().resideInAnyPackage("..repository..")
                .andShould().haveSimpleNameContaining("Repository");

        rule.check(javaClasses);
    }

}
