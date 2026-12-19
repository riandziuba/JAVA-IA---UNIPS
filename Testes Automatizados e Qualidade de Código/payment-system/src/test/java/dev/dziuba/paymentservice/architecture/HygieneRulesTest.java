package dev.dziuba.paymentservice.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;
import org.junit.jupiter.api.Test;

public class HygieneRulesTest {

    private final JavaClasses javaClasses = new ClassFileImporter().importPackages("dev.dziuba.paymentservice");

    @Test
    void shouldNotUseGenericExceptions(){
        ArchRule rule = GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;
        rule.check(javaClasses);
    }

    @Test
    void shouldNotUseDeprecatedClasses(){
        ArchRule rule = GeneralCodingRules.DEPRECATED_API_SHOULD_NOT_BE_USED;
        rule.check(javaClasses);
    }
}
