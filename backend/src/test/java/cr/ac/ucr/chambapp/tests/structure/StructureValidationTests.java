package cr.ac.ucr.chambapp.tests.structure;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.Architectures;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static cr.ac.ucr.chambapp.tests.structure.ArchUnitFacadeConstrains.haveAnyAnnotations;
import static cr.ac.ucr.chambapp.tests.structure.ArchUnitFacadeConstrains.haveImplementedFrom;
import static cr.ac.ucr.chambapp.tests.structure.ArchUnitFacadeConstrains.haveMaxPublicMethods;
import static cr.ac.ucr.chambapp.tests.structure.ArchUnitFacadeConstrains.haveSpecifiedAnnotations;
import static cr.ac.ucr.chambapp.tests.structure.ArchUnitFacadeConstrains.haveSpecifiedMethodAnnotations;
import static cr.ac.ucr.chambapp.tests.structure.ArchUnitFacadeConstrains.haveSpecifiedParameterTypes;
import static cr.ac.ucr.chambapp.tests.structure.ArchUnitFacadeConstrains.haveSpecifiedReturnTypes;
import static cr.ac.ucr.chambapp.tests.structure.StructureValidationTests.BASE;

@AnalyzeClasses(packages = BASE)
public class StructureValidationTests {
    public static final String BASE = "cr.ac.ucr.chambapp";
    private static final int MAX_CONTROLLER_PUBLIC_METHODS = 7;

    @ArchTest
    static final ArchRule VALIDATE_CONTROLLER_CLASSES =
            classes().that().haveNameMatching(".*Controller")
                    .and().resideInAPackage(BASE + ".api.controllers..")
                    .should(haveSpecifiedAnnotations(RestController.class, RequestMapping.class))
                    .andShould(haveMaxPublicMethods(MAX_CONTROLLER_PUBLIC_METHODS))
                    .andShould(haveSpecifiedReturnTypes("api.responses", "http.ResponseEntity"))
                    .andShould(haveSpecifiedParameterTypes("api.request", "java.util.UUID"))
                    .andShould(haveSpecifiedMethodAnnotations(GetMapping.class, PostMapping.class, PutMapping.class,
                            DeleteMapping.class, PatchMapping.class, RequestMapping.class))
                    .as("Controller classes should have the specified annotations, methods and parameters");

    @ArchTest
    static final ArchRule VALIDATE_HANDLERS_CLASSES =
            classes().that().haveNameMatching(".*HandlerImpl")
                    .and().resideInAPackage(BASE + ".handlers.commands..impl..")
                    .should(haveAnyAnnotations(Component.class, Service.class))
                    .andShould(haveMaxPublicMethods(1))
                    .andShould(haveSpecifiedReturnTypes("commands", "java"))
                    .andShould(haveSpecifiedParameterTypes("commands"))
                    .andShould(haveImplementedFrom("commands"))
                    .allowEmptyShould(true)
                    .as("Handlers classes should have the specified annotations, methods and parameters");

    @ArchTest
    static final ArchRule VALIDATE_QUERY_CLASSES =
            classes().that().haveNameMatching(".*QueryImpl")
                    .and().resideInAPackage(BASE + ".handlers.queries..impl..")
                    .should(haveAnyAnnotations(Component.class, Service.class))
                    .andShould(haveMaxPublicMethods(1))
                    .andShould(haveImplementedFrom("queries"))
                    .allowEmptyShould(true)
                    .as("Query classes should be components with a single public method");

    @ArchTest
    static final ArchRule VALIDATE_HANDLER_CONTRACTS_WITHOUT_ENTITIES =
            noClasses().that().resideInAnyPackage(BASE + ".handlers.commands..", BASE + ".handlers.queries..")
                    .and().resideOutsideOfPackage("..impl..")
                    .should().dependOnClassesThat().resideInAPackage(BASE + ".persistence..")
                    .as("Handler contracts (Command/Query/Result) must not expose persistence classes");

    @ArchTest
    static final ArchRule VALIDATE_REPOSITORIES_CLASSES =
            classes().that().haveNameMatching(".*Repository")
                    .and().resideInAPackage(BASE + ".persistence.repositories..")
                    .should().beInterfaces()
                    .andShould().beAssignableTo(JpaRepository.class)
                    .andShould().notBeAnnotatedWith(Repository.class)
                    .as("Repositories should be Spring Data interfaces without @Repository");

    @Test
    public void givenApplicationClassesThenNoLayerViolationsShouldExist() {

        JavaClasses jc = new ClassFileImporter().importPackages(BASE);

        Architectures.LayeredArchitecture arch = layeredArchitecture().consideringAllDependencies()
                .layer("api").definedBy(BASE + ".api..")
                .layer("handlers").definedBy(BASE + ".handlers..")
                .layer("security").definedBy(BASE + ".security..")
                .layer("persistence").definedBy(BASE + ".persistence..")
                .layer("test").definedBy(BASE + ".tests..")

                .whereLayer("api").mayOnlyBeAccessedByLayers("security", "test")
                .whereLayer("handlers").mayOnlyBeAccessedByLayers("api", "test")
                .whereLayer("persistence").mayOnlyBeAccessedByLayers("handlers", "security", "test");

        arch.check(jc);
    }
}
