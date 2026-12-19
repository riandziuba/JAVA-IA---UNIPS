package dev.dziuba.paymentservice.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.Test;

public class RepositoryAccessRulesTest {
    private final JavaClasses javaClasses = new ClassFileImporter().importPackages("dev.dziuba.paymentservice");

    @Test
    void controllerTest(){
        ArchRule rule = ArchRuleDefinition.noClasses()
                .that()
                .resideInAnyPackage("..controller..")
                .should()
                .accessClassesThat()
                .resideInAPackage("..repository..");

        rule.check(javaClasses);
    }

    @Test
    void repositoryTest(){
        ArchRule rule = ArchRuleDefinition.classes()
                .that().resideInAPackage("..repository..")
                .should().beInterfaces();

        rule.check(javaClasses);
    }
}
