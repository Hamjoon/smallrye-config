package io.smallrye.config;

import static io.smallrye.config.ConfigMapping.NamingStrategy.KEBAB_CASE;
import static io.smallrye.config.ConfigMapping.NamingStrategy.VERBATIM;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import static io.smallrye.config.ConfigMapping.NamingStrategy.SNAKE_CASE;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// import static io.smallrye.config.ConfigMapping.NamingStrategy.CAMEL_CASE;

class ConfigMappingInterface_getNamingStrategy_Test {

    /**
     * Interface without a {@link ConfigMapping} annotation.
     * The default naming strategy (KEBAB_CASE) must be returned.
     */
    interface NoConfigMapping {

        String host();
    }

    /**
     * Interface annotated with {@link ConfigMapping} that explicitly sets
     * the naming strategy to VERBATIM.
     */
    @ConfigMapping(prefix = "test", namingStrategy = VERBATIM)
    interface WithVerbVerb {

        String host();
    }

    /**
     * Interface without a {@link ConfigMapping} annotation.
     */
    interface NoAnnotationConfig {

        String host();
    }

    /**
     * Interface annotated with {@link ConfigMapping} using SNAKE_CASE.
     */
    @ConfigMapping(prefix = "snake", namingStrategy = SNAKE_CASE)
    interface SnakeCaseConfig {

        String host();
    }

    /**
     * Interface annotated with {@link ConfigMapping} using CAMEL_CASE.
     */
//     @ConfigMapping(prefix = "camel", namingStrategy = CAMEL_CASE)
    interface CamelCaseConfig {

        String host();
    }

    /**
     * Interface annotated with {@link ConfigMapping} but without an explicit
     * namingStrategy attribute – the annotation default (KEBAB_CASE) should be used.
     */
    @ConfigMapping(prefix = "default")
    interface DefaultNamingConfig {

        String host();
    }

    /**
     * Provides a stream of arguments: the interface class to inspect and the
     * expected {@link ConfigMapping.NamingStrategy}.
     */
//     static Stream<Arguments> namingStrategyProvider() {
//         return Stream.of(// JSON test cases
//         Arguments.of(NoAnnotationConfig.class, KEBAB_CASE), Arguments.of(SnakeCaseConfig.class, SNAKE_CASE), Arguments.of(CamelCaseConfig.class, CAMEL_CASE), Arguments.of(DefaultNamingConfig.class, KEBAB_CASE), // Original test fixtures (kept for completeness)
//         Arguments.of(NoConfigMapping.class, KEBAB_CASE), Arguments.of(WithVerbVerb.class, VERBATIM));
//     }

    @Test
    void getNamingStrategy_returnsDefaultWhenNoConfigMapping() {
        // Obtain the metadata object for the interface that lacks @ConfigMapping
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(NoConfigMapping.class);
        // Verify that the default naming strategy is used
        assertEquals(KEBAB_CASE, mapping.getNamingStrategy(), "Expected default naming strategy KEBAB_CASE when @ConfigMapping is absent");
    }

    @Test
    void getNamingStrategy_returnsExplicitStrategyFromAnnotation() {
        // Obtain the metadata object for the interface that defines VERBATIM
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(WithVerbVerb.class);
        // Verify that the naming strategy defined in the annotation is returned
        assertEquals(VERBATIM, mapping.getNamingStrategy(), "Expected naming strategy VERBATIM as defined in @ConfigMapping");
    }

    @ParameterizedTest(name = "[{index}] Interface {0} => expected {1}")
    @MethodSource("namingStrategyProvider")
    void getNamingStrategy_returnsExpectedStrategy(Class<?> interfaceClass, ConfigMapping.NamingStrategy expectedStrategy) {
        // Obtain the metadata object for the supplied interface
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(interfaceClass);
        // Verify that the naming strategy matches the expectation
        assertEquals(expectedStrategy, mapping.getNamingStrategy(), () -> String.format("Naming strategy for %s should be %s", interfaceClass.getSimpleName(), expectedStrategy));
    }
}