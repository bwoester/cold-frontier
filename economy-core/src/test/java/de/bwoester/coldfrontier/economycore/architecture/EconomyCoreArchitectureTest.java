package de.bwoester.coldfrontier.economycore.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.stream.Stream;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class EconomyCoreArchitectureTest {
    private static final String CORE = "de.bwoester.coldfrontier.economycore.";

    @Test
    void domainDependenciesFollowThePackageBoundaries() {
        var core = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(CORE.substring(0, CORE.length() - 1));
        classes().should().onlyDependOnClassesThat().resideInAnyPackage("java..", CORE + ".").check(core);
        slices().matching(CORE + "(*)..").should().beFreeOfCycles().check(core);
        dependencies("quantity").check(core);
        dependencies("catalog").check(core);
        dependencies("stock", "quantity", "catalog").check(core);
        dependencies("production", "quantity", "catalog").check(core);
        dependencies("simulation", "stock", "production", "catalog", "quantity").check(core);
    }

    private static ArchRule dependencies(String source, String... targets) {
        String[] allowed = Stream.concat(Stream.of("java..", CORE + source),
                        Arrays.stream(targets).map(CORE::concat))
                .toArray(String[]::new);
        return classes().that().resideInAPackage(CORE + source)
                .should().onlyDependOnClassesThat().resideInAnyPackage(allowed);
    }
}
