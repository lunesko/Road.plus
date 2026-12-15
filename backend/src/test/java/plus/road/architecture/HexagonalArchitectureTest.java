package plus.road.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

class HexagonalArchitectureTest {
    @Test void coreDependenciesPointInward() {
        var production = new ClassFileImporter()
                .withImportOption(new com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests())
                .importPackages("plus.road");
        classes().that().resideInAPackage("plus.road.domain..").should().onlyDependOnClassesThat()
                .resideInAnyPackage("java..", "plus.road.domain..").check(production);
        classes().that().resideInAPackage("plus.road.application..").should().onlyDependOnClassesThat()
                .resideInAnyPackage("java..", "plus.road.domain..", "plus.road.application..").check(production);
    }
}
