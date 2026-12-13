package io.smallrye.config;

import static io.smallrye.config.ConfigMapping.NamingStrategy;
import static io.smallrye.config.ConfigMapping.NamingStrategy.VERBATIM;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static io.smallrye.config.ConfigMapping.NamingStrategy.SNAKE_CASE;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigMappingInterface_getNamingStrategy_Test {

    /**
     * Interface with {@code @ConfigMapping} that explicitly sets the naming
     * strategy to {@link NamingStrategy#VERBATIM}.
     */
    @ConfigMapping(prefix = "test", namingStrategy = VERBATIM)
    interface WithVerb {
        // empty marker interface
    }

    /**
     * Interface without {@code @ConfigMapping}.
     */
    interface NoAnnotation {
        // empty marker interface
    }

    /**
     * Interface with {@code @ConfigMapping} that explicitly sets SNAKE_CASE.
     */
    @ConfigMapping(prefix = "snake", namingStrategy = SNAKE_CASE)
    interface WithSnake {
        // empty marker interface
    }

    /**
     * Interface with {@code @ConfigMapping} but **without** a namingStrategy attribute.
     *  The annotation's default is KEBAB_CASE.
     */
    @ConfigMapping(prefix = "default")
    interface WithDefault {
        // empty marker interface
    }

    /**
     * Provides a stream of arguments: the interface class to test and the expected
     * {@link NamingStrategy} that {@link ConfigMappingInterface#getNamingStrategy()}
     * should return.
     */
    static Stream<Arguments> namingStrategyProvider() {
        return Stream.of(// 1. Explicit SNAKE_CASE via annotation
        Arguments.of(WithSnake.class, SNAKE_CASE), // 2. Explicit VERBATIM via annotation (already covered by an existing test,
        //    kept here for completeness)
        Arguments.of(WithVerb.class, VERBATIM), // 3. No @ConfigMapping annotation → default KEBAB_CASE
        Arguments.of(NoAnnotation.class, NamingStrategy.KEBAB_CASE), // 4. Annotation present but namingStrategy omitted → default KEBAB_CASE
        Arguments.of(WithDefault.class, NamingStrategy.KEBAB_CASE));
    }

    @Test
    void getNamingStrategy_defaultsToKebabCaseWhenNoAnnotation() {
        // Obtain the ConfigMappingInterface for the marker interface
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(NoAnnotation.class);
        // Verify the naming strategy is the default KEBAB_CASE
        assertEquals(NamingStrategy.KEBAB_CASE, mapping.getNamingStrategy(), "Expected default naming strategy to be KEBAB_CASE when no @ConfigMapping is present");
    }

    @Test
    void getNamingStrategy_respectsAnnotationValue() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithVerb.class);
        // Verify the naming strategy matches the value defined in the annotation
        assertEquals(VERBATIM, mapping.getNamingStrategy(), "Expected naming strategy to be VERBATIM as defined by @ConfigMapping");
    }

    @ParameterizedTest(name = "[{index}] Interface {0} → expected {1}")
    @MethodSource("namingStrategyProvider")
    void getNamingStrategy_returnsExpectedStrategy(Class<?> iface, NamingStrategy expected) {
        // Obtain the ConfigMappingInterface representation for the supplied interface
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(iface);
        // Verify that the naming strategy matches the expectation
        assertEquals(expected, mapping.getNamingStrategy(), () -> "Naming strategy for interface " + iface.getSimpleName() + " should be " + expected);
    }

    @Test
    void getNamingStrategy_respectsVerbAnnotationValue() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithVerb.class);
        assertEquals(VERBATIM, mapping.getNamingStrategy(), "Expected naming strategy to be VERBATIM as defined by @ConfigMapping");
    }

    @Test
    void getNamingStrategy_respectsSnakeAnnotationValue() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithSnake.class);
        assertEquals(SNAKE_CASE, mapping.getNamingStrategy(), "Expected naming strategy to be SNAKE_CASE as defined by @ConfigMapping");
    }

    @Test
    void getNamingStrategy_usesAnnotationDefaultWhenNotSpecified() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithDefault.class);
        assertEquals(NamingStrategy.KEBAB_CASE, mapping.getNamingStrategy(), "Expected default naming strategy KEBAB_CASE when @ConfigMapping does not specify one");
    }
}
