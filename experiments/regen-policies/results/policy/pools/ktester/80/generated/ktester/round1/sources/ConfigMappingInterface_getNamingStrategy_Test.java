package io.smallrye.config;

import static io.smallrye.config.ConfigMapping.NamingStrategy.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getNamingStrategy_Test {

    /**
     * Naming strategy set to SNAKE_CASE (CAMEL_CASE does not exist in this version of the API).
     */
    @ConfigMapping(prefix = "camel", namingStrategy = SNAKE_CASE)
    interface CamelCaseConfig {
    }

    /**
     * Interface annotated with {@code @ConfigMapping} but without a namingStrategy attribute.
     * The default strategy (KEBAB_CASE) should be used.
     */
    @ConfigMapping(prefix = "default")
    interface DefaultNamingStrategyConfig {
        // No methods are needed for this test
    }

    /**
     * Interface without any {@code @ConfigMapping} annotation.
     * The method should still fall back to the default KEBAB_CASE.
     */
    interface NoAnnotationConfig {
        // No methods are needed for this test
    }

    /**
     * Explicitly defines VERBATIM naming strategy.
     */
    @ConfigMapping(prefix = "explicit", namingStrategy = VERBATIM)
    interface ExplicitNamingStrategyConfig {
        // No methods needed
    }

    /**
     * Naming strategy set to SNAKE_CASE.
     */
    @ConfigMapping(prefix = "snake", namingStrategy = SNAKE_CASE)
    interface SnakeCaseConfig {
    }

    /**
     * @ConfigMapping present but without namingStrategy attribute.
     */
    @ConfigMapping(prefix = "noStrategy")
    interface NoNamingStrategyAnnotation {
    }

    /**
     * Parent interface defines SNAKE_CASE, child does NOT inherit it.
     */
    @ConfigMapping(prefix = "parent", namingStrategy = SNAKE_CASE)
    interface ParentWithNamingStrategy {
    }

    /**
     * Sub‑interface that extends a parent with a naming strategy but has no annotation itself.
     */
    interface SubInterfaceWithoutAnnotation extends ParentWithNamingStrategy {
    }

    /**
     * Explicitly sets KEBAB_CASE (the default value) – should return KEBAB_CASE.
     */
    @ConfigMapping(prefix = "kebab", namingStrategy = KEBAB_CASE)
    interface ExplicitKebabCase {
    }

    /**
     * Other annotation attributes present – namingStrategy should still be SNAKE_CASE.
     */
    @ConfigMapping(prefix = "my.prefix", namingStrategy = SNAKE_CASE)
    interface WithOtherAttributes {
    }

    /**
     * Supplies the test data for {@link #getNamingStrategy_variousScenarios(Class, ConfigMapping.NamingStrategy)}.
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the interface class to inspect</li>
     *   <li>the expected {@link ConfigMapping.NamingStrategy}</li>
     * </ul>
     */
    private static Stream<Arguments> namingStrategyProvider() {
        return Stream.of(// Default case – no @ConfigMapping annotation
        Arguments.of(NoAnnotationConfig.class, KEBAB_CASE), // Explicit strategies
        Arguments.of(SnakeCaseConfig.class, SNAKE_CASE), // Annotation present but namingStrategy omitted
        Arguments.of(NoNamingStrategyAnnotation.class, KEBAB_CASE), // Sub‑interface without its own annotation should NOT inherit parent’s strategy
        Arguments.of(SubInterfaceWithoutAnnotation.class, KEBAB_CASE), // Explicitly set to KEBAB_CASE (still the default, but should be returned as set)
        Arguments.of(ExplicitKebabCase.class, KEBAB_CASE), // Presence of other annotation attributes must not affect retrieval
        Arguments.of(WithOtherAttributes.class, SNAKE_CASE));
    }

    @Test
    void getNamingStrategy_whenExplicitlyDefined_returnsThatStrategy() {
        // Obtain the metadata representation for the annotated interface
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(ExplicitNamingStrategyConfig.class);
        // Verify that the naming strategy matches the one defined in the annotation
        assertEquals(VERBATIM, mapping.getNamingStrategy(), "Naming strategy should be VERBATIM as defined in the @ConfigMapping annotation");
    }

    @Test
    void getNamingStrategy_whenNotDefined_returnsDefaultKebabCase() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(DefaultNamingStrategyConfig.class);
        assertEquals(KEBAB_CASE, mapping.getNamingStrategy(), "Naming strategy should default to KEBAB_CASE when not specified in @ConfigMapping");
    }

    @Test
    void getNamingStrategy_whenNoConfigMappingAnnotation_returnsDefaultKebabCase() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(NoAnnotationConfig.class);
        assertEquals(KEBAB_CASE, mapping.getNamingStrategy(), "Naming strategy should default to KEBAB_CASE when @ConfigMapping annotation is absent");
    }

    /**
     * Parameterized test that verifies {@code getNamingStrategy()} returns the expected
     * {@link ConfigMapping.NamingStrategy} for a variety of annotated (or non‑annotated) interfaces.
     */
    @ParameterizedTest(name = "{index} => interface={0}, expected={1}")
    @MethodSource("namingStrategyProvider")
    void getNamingStrategy_variousScenarios(Class<?> interfaceClass, ConfigMapping.NamingStrategy expected) {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(interfaceClass);
        assertEquals(expected, mapping.getNamingStrategy(), () -> "Unexpected naming strategy for interface " + interfaceClass.getSimpleName());
    }
}
