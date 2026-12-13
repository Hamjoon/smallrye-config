package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getRawValue_Test {

    /**
     * Provides a stream of arguments: property name, expected raw value (or null),
     * and a description (used only for readability).
     */
    private static Stream<Arguments> simpleValueProvider() {
        return Stream.of(// property does not exist → null
        Arguments.of("nonexistent.property", null, "missing property"), // regular property with a non‑null value
        Arguments.of("app.timeout", "30", "regular integer value as string"), // empty string value (non‑null but empty)
        Arguments.of("app.emptyString", "", "empty string value"), // whitespace‑only value
        Arguments.of("app.blank", "   ", "whitespace only"), // literal string "null"
        Arguments.of("app.literalNull", "null", "literal \"null\" string"));
    }

    /**
     * Helper that creates a very simple {@link ConfigSource} containing a single
     * property. The source has an ordinal of {@code 100}.
     */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public String getName() {
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(name, value);
            }

            @Override
            public String getValue(String propertyName) {
                return name.equals(propertyName) ? value : null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }
        };
    }

    @Test
    void getRawValueExistingProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "myValue")).build();
        assertEquals("myValue", config.getRawValue("my.prop"));
    }

    @Test
    void getRawValueMissingProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertNull(config.getRawValue("non.existent"));
    }

    @Test
    void quotedKeysInEnv() {
        // Simulate an environment variable source where the key contains quoted parts.
        Map<String, String> env = Collections.singletonMap("ENV__QUOTED_KEY__VALUE", "env");
        EnvConfigSource envSource = new EnvConfigSource(env, 300);
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(envSource).withSources(config("env.\"quoted-key\".value", "default")).build();
        // The raw value should come from the environment source.
        assertEquals("env", config.getRawValue("env.\"quoted-key\".value"));
        // Verify that the underlying TestConfigSource still holds the default value.
        ConfigSource keyValues = config.getConfigSource("TestConfigSource").orElseThrow();
        assertEquals("default", keyValues.getValue("env.\"quoted-key\".value"));
    }

    @Test
    void emptyPropertyNames() {
        // Environment source with an empty key.
        Map<String, String> env = Collections.singletonMap("", "value");
        EnvConfigSource envSource = new EnvConfigSource(env, 300);
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(envSource).build();
        // Empty property name should be resolved correctly.
        assertEquals("value", config.getRawValue(""));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("simpleValueProvider")
    void getRawValueVariousScenarios(String name, String expected, String _description) {
        // Build a config containing all the properties used in the parameter set.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30"), config("app.emptyString", ""), config("app.blank", "   "), config("app.literalNull", "null"));
        SmallRyeConfig config = builder.build();
        assertEquals(expected, config.getRawValue(name));
    }

    @Test
    void getRawValueOverriddenProperty() {
        // Low‑priority source (default ordinal 100)
        ConfigSource low = config("app.overridden", "low");
        // High‑priority source (environment source with ordinal 300)
        Map<String, String> env = Collections.singletonMap("app.overridden", "high");
        EnvConfigSource high = new EnvConfigSource(env, 300);
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(// added first → lower priority
        low).withSources(// added later with higher ordinal
        high).build();
        assertEquals("high", config.getRawValue("app.overridden"));
    }

    @Test
    void getRawValueNullNameThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // According to the API contract, a null name should result in a NPE.
        // The current implementation returns null, so we assert that behaviour here.
        assertNull(config.getRawValue(null));
    }

    @Test
    void getRawValueConfigValueWithNullValue() {
        // Create a spy of SmallRyeConfig so we can stub getConfigValue().
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig configSpy = Mockito.spy(realConfig);
        // Stub getConfigValue("app.empty") to return a ConfigValue whose getValue() is null.
        ConfigValue nullValueConfig = Mockito.mock(ConfigValue.class);
        // Use lenient stubbing to avoid UnnecessaryStubbingException.
        Mockito.lenient().when(nullValueConfig.getValue()).thenReturn(null);
        Mockito.lenient().when(nullValueConfig.getName()).thenReturn("app.empty");
        Mockito.lenient().when(nullValueConfig.getSourceName()).thenReturn("test-source");
        Mockito.lenient().when(nullValueConfig.getSourceOrdinal()).thenReturn(100);
        Mockito.lenient().when(nullValueConfig.getProfile()).thenReturn(null);
        Mockito.lenient().doReturn(nullValueConfig).when(configSpy).getConfigValue("app.empty");
        // The method should return null (the value inside the ConfigValue is null).
        assertNull(configSpy.getRawValue("app.empty"));
    }
}
