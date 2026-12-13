package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import org.eclipse.microprofile.config.ConfigValue;
import org.mockito.Mockito;
import org.junit.jupiter.api.extension.ExtendWith;
// import org.eclipse.microprofile.config.spi.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getRawValue_Test {

    /**
     * Very small {@link ConfigSource} implementation used only for unit tests.
     */
    private static class SimpleConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final int ordinal;

        SimpleConfigSource(Map<String, String> properties, int ordinal) {
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return "SimpleConfigSource";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    private static Stream<Arguments> provideSimpleCases() {
        return Stream.of(// property exists and returns a non‑null string
        Arguments.of("app.timeout", "30"), // property exists with empty string value
        Arguments.of("app.emptyString", ""), // property exists with leading/trailing spaces – raw value must be unchanged
        Arguments.of("app.whitespace", "  value  "), // property with special characters in the name
        Arguments.of("app.special!@#", "special"), // empty property name – the builder treats it as a valid key
        Arguments.of("", "emptyKeyValue"), // non‑existent property – should return null
        Arguments.of("non.existent", null), // empty string as name – treated as missing property
        Arguments.of("", null), // whitespace‑only name – not a valid property, should return null
        Arguments.of("   ", null));
    }

    /**
     * Creates a {@link ConfigSource} that contains a single property.
     *
     * @param name  property name
     * @param value property value (may be {@code null})
     * @return a {@link ConfigSource} with default ordinal 100
     */
    private static ConfigSource config(String name, String value) {
        Map<String, String> map = new HashMap<>();
        // a null value cannot be stored in a Map – the test that needs a null
        // value uses a Mockito spy, so we simply ignore nulls here.
        if (value != null) {
            map.put(name, value);
        }
        return new SimpleConfigSource(map, ordinal);
    }

    /**
     * Creates a {@link ConfigSource} that contains a single property with a
     * specific ordinal.
     *
     * @param name    property name
     * @param value   property value (may be {@code null})
     * @param ordinal source ordinal
     * @return a {@link ConfigSource}
     */
    private static ConfigSource config(String name, String value, int ordinal) {
        Map<String, String> map = new HashMap<>();
        // a null value cannot be stored in a Map – the test that needs a null
        // value uses a Mockito spy, so we simply ignore nulls here.
        if (value != null) {
            map.put(name, value);
        }
        return new SimpleConfigSource(map, ordinal);
    }

    @Test
    void getRawValue_existingProperty_returnsValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
        assertEquals("1234", config.getRawValue("my.prop"));
    }

    @Test
    void getRawValue_missingProperty_returnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        assertNull(config.getRawValue("non.existent"));
    }

    @Test
    void getRawValue_envSourceWithQuotedKey_resolvesCorrectly() {
        // Env source uses underscores as separators; we also add a default source
        // to verify that the raw value comes from the env source (higher priority).
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(new EnvConfigSource(Collections.singletonMap("ENV__QUOTED_KEY__VALUE", "envValue"), 300)).withSources(config("env.\"quoted-key\".value", "defaultValue")).build();
        assertEquals("envValue", config.getRawValue("env.\"quoted-key\".value"));
    }

    @Test
    void getRawValue_emptyPropertyName_returnsValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDefaultInterceptors().withSources(new EnvConfigSource(Collections.singletonMap("", "emptyKeyValue"), 300)).build();
        assertEquals("emptyKeyValue", config.getRawValue(""));
    }

    @Test
    void getRawValue_fromPropertiesFile(@TempDir Path tempDir) throws Exception {
        File file = tempDir.resolve("application.properties").toFile();
        java.util.Properties props = new java.util.Properties();
        props.setProperty("my.prop", "fileValue");
        try (FileOutputStream out = new FileOutputStream(file)) {
            props.store(out, null);
        }
        SmallRyeConfig config = new SmallRyeConfigBuilder().forClassLoader(new URLClassLoader(new URL[] { tempDir.toUri().toURL() })).addPropertiesSources().build();
        assertEquals("fileValue", config.getRawValue("my.prop"));
    }

    @Test
    void getRawValue_multipleSources_priorityOrder() {
        // The later source has higher ordinal (500) and should win.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "low")).withSources(config("my.prop", "high", 500)).build();
        assertEquals("high", config.getRawValue("my.prop"));
    }

    @ParameterizedTest(name = "{index} ⇒ name=''{0}'', expected=''{1}''")
    @MethodSource("provideSimpleCases")
    void getRawValue_variousScenarios(String name, String expected) {
        // Build a config that contains all keys used in the parameterised test.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// normal value
        config("app.timeout", "30"), // empty string value
        config("app.emptyString", ""), // value with surrounding spaces
        config("app.whitespace", "  value  "), // special‑character key
        config("app.special!@#", "special"), // empty key (invalid, but we add it to verify that the raw value can be retrieved if a source somehow provides it)
        config("", "emptyKeyValue")).build();
        assertEquals(expected, config.getRawValue(name));
    }

    @Test
    void getRawValue_propertyExistsButValueIsNull_returnsNull() {
        // Build a minimal config (no real sources needed)
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        // Spy the instance so we can stub getConfigValue(...)
        SmallRyeConfig spy = Mockito.spy(realConfig);
        // Mock a ConfigValue whose getValue() returns null
        ConfigValue nullValue = Mockito.mock(ConfigValue.class);
        Mockito.when(nullValue.getValue()).thenReturn(null);
        Mockito.doReturn(nullValue).when(spy).getConfigValue("app.empty");
        assertNull(spy.getRawValue("app.empty"));
    }

    @Test
    void getRawValue_nameIsNull_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getRawValue(null));
    }

    @Test
    void getRawValue_configSourceThrowsConfigException_propagates() {
        // Spy a config and make getConfigValue throw ConfigException
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doThrow(new ConfigException("boom")).when(spy).getConfigValue("error.prop");
        ConfigException ex = assertThrows(ConfigException.class, () -> spy.getRawValue("error.prop"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getRawValue_invalidPropertyName_throwsIllegalArgumentException() {
        // Spy a config and make getConfigValue throw IllegalArgumentException
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doThrow(new IllegalArgumentException("Invalid name")).when(spy).getConfigValue("invalid\u0000name");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spy.getRawValue("invalid\u0000name"));
        assertEquals("Invalid name", ex.getMessage());
    }
}