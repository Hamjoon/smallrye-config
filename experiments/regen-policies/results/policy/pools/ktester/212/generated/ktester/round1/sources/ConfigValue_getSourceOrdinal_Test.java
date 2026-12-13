package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getSourceOrdinal_Test {

    // -----------------------------------------------------------------------
    public static class ConfigValueConfigSource implements org.eclipse.microprofile.config.spi.ConfigSource {

        private final java.util.Map<String, String> properties = java.util.Collections.singletonMap("my.prop", "1234");

        @Override
        public java.util.Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return getClass().getSimpleName();
        }

        @Override
        public int getOrdinal() {
            return 1000;
        }
    }

    public static class ConfigValueLowerConfigSource implements org.eclipse.microprofile.config.spi.ConfigSource {

        private final java.util.Map<String, String> properties = java.util.Collections.singletonMap("my.prop", "5678");

        @Override
        public java.util.Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return getClass().getSimpleName();
        }

        @Override
        public int getOrdinal() {
            return 900;
        }
    }

    /**
     * Supplies the different ordinal values required by the parameterized test.
     */
    static Stream<Arguments> ordinalProvider() {
        return Stream.of(// ordinary positive value
        arguments(5, 5), // negative value
        arguments(-1, -1), // upper bound
        arguments(Integer.MAX_VALUE, Integer.MAX_VALUE), // lower bound
        arguments(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    /**
     * When no source ordinal is set via the builder the default value should be {@code 0}.
     */
    @Test
    void getSourceOrdinal_defaultIsZero() {
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").build();
        assertEquals(0, configValue.getSourceOrdinal(), "The default source ordinal should be 0 when not explicitly set");
    }

    /**
     * When a source ordinal is supplied through the builder it must be returned unchanged.
     */
    @Test
    void getSourceOrdinal_customOrdinalIsReturned() {
        int expectedOrdinal = 1234;
        ConfigValue configValue = ConfigValue.builder().withName("custom.prop").withConfigSourceOrdinal(expectedOrdinal).build();
        assertEquals(expectedOrdinal, configValue.getSourceOrdinal(), "The source ordinal returned must match the value provided via the builder");
    }

    /**
     * Integration test that builds a {@link SmallRyeConfigBuilder} with a custom
     * {@link ConfigSource}. The {@link ConfigValue} obtained from the config must
     * expose the ordinal of the source that supplied the property.
     */
    @Test
    void getSourceOrdinal_fromConfigSource() {
        Config config = new SmallRyeConfigBuilder().addDefaultSources().addDefaultInterceptors().// ordinal 1000
        withSources(new ConfigValueConfigSource()).// ordinal 900 (lower priority)
        withSources(new ConfigValueLowerConfigSource()).build();
        // Use the MicroProfile ConfigValue interface (different from io.smallrye.config.ConfigValue)
        org.eclipse.microprofile.config.ConfigValue configValue = config.getConfigValue("my.prop");
        // The higher‑ordinal source (1000) should win, therefore the ordinal exposed
        // by ConfigValue must be 1000.
        assertEquals(1000, configValue.getSourceOrdinal(), "The source ordinal should reflect the ordinal of the ConfigSource that provided the value");
    }

    /**
     * Parameterized test covering a range of explicit ordinal values, including
     * positive, negative, and the integer limits. The builder is used to set the
     * ordinal and the getter must return the exact same value.
     */
    @ParameterizedTest(name = "[{index}] ordinal={0} → expected={1}")
    @MethodSource("ordinalProvider")
    void getSourceOrdinal_variousValues(int ordinal, int expected) {
        ConfigValue configValue = ConfigValue.builder().withName("various.prop").withConfigSourceOrdinal(ordinal).build();
        assertEquals(expected, configValue.getSourceOrdinal(), () -> "Expected ordinal " + expected + " but got " + configValue.getSourceOrdinal());
    }
}
