package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_isBeanStyleGetters_Test {

    /**
     * Dummy interface without any {@code @ConfigMapping} annotation.
     */
    interface NoAnnotation {

        String value();
    }

    /**
     * Dummy interface without any {@code @ConfigMapping} annotation.
     */
//     interface NoAnnotation {

        String value();
    }

    /**
     * Dummy configuration interface with beanStyleGetters enabled.
     */
    @ConfigMapping(prefix = "test", beanStyleGetters = true)
    interface BeanStyleEnabled {

        String value();
    }

    /**
     * Dummy configuration interface with beanStyleGetters disabled (default).
     */
    @ConfigMapping(prefix = "test")
    interface BeanStyleDisabled {

        String value();
    }

    /**
     * Supplies the test data for {@link #isBeanStyleGetters_behaviour(Class, boolean, String)}.
     *
     * @return a stream of arguments: interface class, expected result, and description
     */
    static Stream<Arguments> beanStyleGetterProvider() {
        return Stream.of(arguments(NoAnnotation.class, false, "Returns false when the interface is not annotated with @ConfigMapping"), arguments(BeanStyleEnabled.class, true, "Returns true when @ConfigMapping.beanStyleGetters is true"), arguments(BeanStyleDisabled.class, false, "Returns false when @ConfigMapping.beanStyleGetters is false (default)"));
    }

    @Test
    void isBeanStyleGetters_returnsTrueWhenAnnotationEnabled() {
        // given
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(BeanStyleEnabled.class);
        // when
        boolean result = mapping.isBeanStyleGetters();
        // then
        assertTrue(result, "isBeanStyleGetters() should return true when @ConfigMapping.beanStyleGetters is true");
    }

    @Test
    void isBeanStyleGetters_returnsFalseWhenAnnotationNotEnabled() {
        // given
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(BeanStyleDisabled.class);
        // when
        boolean result = mapping.isBeanStyleGetters();
        // then
        assertFalse(result, "isBeanStyleGetters() should return false when @ConfigMapping.beanStyleGetters is false (default)");
    }

    @Test
    void isBeanStyleGetters_returnsFalseWhenNoConfigMappingAnnotation() {
        // given an interface without @ConfigMapping
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(NoAnnotation.class);
        // when
        boolean result = mapping.isBeanStyleGetters();
        // then
        assertFalse(result, "isBeanStyleGetters() should return false when the interface is not annotated with @ConfigMapping");
    }

    /**
     * Parameterized test that verifies {@link ConfigMappingInterface#isBeanStyleGetters()}
     * for the three relevant annotation configurations.
     *
     * @param interfaceClass the interface to be wrapped by {@link ConfigMappingInterface}
     * @param expectedResult the expected boolean result from {@code isBeanStyleGetters()}
     * @param description a short description used in the assertion message
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("beanStyleGetterProvider")
    void isBeanStyleGetters_behaviour(Class<?> interfaceClass, boolean expectedResult, String description) {
        // given: obtain the metadata wrapper for the supplied interface
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(interfaceClass);
        // when: invoke the method under test
        boolean result = mapping.isBeanStyleGetters();
        // then: the result must match the expectation
        if (expectedResult) {
            assertTrue(result, description);
        } else {
            assertFalse(result, description);
        }
    }
}