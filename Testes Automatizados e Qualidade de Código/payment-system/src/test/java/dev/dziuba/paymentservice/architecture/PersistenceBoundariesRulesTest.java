package dev.dziuba.paymentservice.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

public class PersistenceBoundariesRulesTest {
    private final JavaClasses javaClasses = new ClassFileImporter().importPackages("dev.dziuba.paymentservice");

    @Test
    void entityTest(){
        ArchRule rule = ArchRuleDefinition.classes()
                .that().areAnnotatedWith(Entity.class)
                .should().resideInAPackage("..model..");

        rule.check(javaClasses);
    }

    @Test
    void dtoTest() {
        ArchRule rule = ArchRuleDefinition.classes()
                .that().resideInAnyPackage("..controller..", "..dto..")
                .should().notBeAnnotatedWith(Entity.class);

        rule.check(javaClasses);
    }
}
