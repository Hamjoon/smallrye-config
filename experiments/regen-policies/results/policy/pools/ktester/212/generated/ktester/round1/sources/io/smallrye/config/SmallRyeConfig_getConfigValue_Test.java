package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import java.util.Set;
// added
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigValue_Test {

    /* --------------------------------------------------------------------- */
    private SmallRyeConfig withMockedInterceptor(ConfigSourceInterceptorContext mockedContext) throws Exception {
        // Build a normal config instance – the internal structure is irrelevant
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Obtain the private inner class SmallRyeConfig.ConfigSources via reflection
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        Object configSources = csField.get(config);
        // Set the interceptorChain field inside ConfigSources to the mocked context
        Field icField = configSources.getClass().getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        icField.set(configSources, mockedContext);
        return config;
    }

    /**
     * Simple {@link ConfigSource} that contains a single key/value pair.
     */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = Collections.singletonMap(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source-" + key;
            }

            @Override
            public int getOrdinal() {
                // default ordinal used by SmallRyeConfig for user‑supplied sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getConfigValue_whenPropertyExists_returnsConfigValueWithValue() {
        // given – a config containing a known property
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
        // when
        ConfigValue configValue = config.getConfigValue("my.prop");
        // then
        assertNotNull(configValue, "ConfigValue should never be null");
        assertEquals("my.prop", configValue.getName(), "ConfigValue name must match the requested key");
        assertEquals("1234", configValue.getValue(), "ConfigValue should contain the stored value");
        // source may be null (depends on the interceptor chain), but the contract does not require it
    }

    @Test
    void getConfigValue_whenPropertyDoesNotExist_returnsEmptyConfigValue() {
        // given – a config without the requested property
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("other.prop", "value")).build();
        // when
        ConfigValue configValue = config.getConfigValue("missing.prop");
        // then
        assertNotNull(configValue, "Even for missing keys a ConfigValue instance is returned");
        assertEquals("missing.prop", configValue.getName(), "Name must be the queried key");
        assertNull(configValue.getValue(), "Value must be null for a missing property");
        assertNull(configValue.getSourceName(), "Source name should be null when the property is absent");
    }

    @Test
    void getConfigValue_isIdempotent_forRepeatedCalls() {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("repeat.prop", "yes")).build();
        // when – call the method twice
        ConfigValue first = config.getConfigValue("repeat.prop");
        ConfigValue second = config.getConfigValue("repeat.prop");
        // then – both results are equal and contain the same data
        assertEquals(first.getName(), second.getName());
        assertEquals(first.getValue(), second.getValue());
        assertEquals(first.getSourceName(), second.getSourceName());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_interceptorReturnsConfigValue() throws Exception {
        // given – a ConfigValue that the interceptor will return
        ConfigValue expected = ConfigValue.builder().withName("app.timeout").withValue("30").build();
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed("app.timeout")).thenReturn(expected);
        SmallRyeConfig config = withMockedInterceptor(ctx);
        // when
        ConfigValue actual = config.getConfigValue("app.timeout");
        // then – the exact same instance must be returned
        assertSame(expected, actual, "The ConfigValue returned by the interceptor should be forwarded unchanged");
    }

    @Test
    void getConfigValue_interceptorReturnsConfigValueWithNullValue() throws Exception {
        ConfigValue expected = ConfigValue.builder().withName("empty.property").withValue(null).build();
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed("empty.property")).thenReturn(expected);
        SmallRyeConfig config = withMockedInterceptor(ctx);
        ConfigValue actual = config.getConfigValue("empty.property");
        assertSame(expected, actual, "Even a ConfigValue with a null value must be returned unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_interceptorReturnsNull_buildsFallback() throws Exception {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed("missing.property")).thenReturn(null);
        SmallRyeConfig config = withMockedInterceptor(ctx);
        ConfigValue actual = config.getConfigValue("missing.property");
        assertNotNull(actual, "Fallback ConfigValue must never be null");
        assertEquals("missing.property", actual.getName(), "Fallback ConfigValue name must match the argument");
        assertNull(actual.getValue(), "Fallback ConfigValue value must be null");
        assertNull(actual.getSourceName(), "Fallback ConfigValue sourceName must be null");
    }

    @Test
    void getConfigValue_interceptorReturnsNull_emptyName() throws Exception {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed("")).thenReturn(null);
        SmallRyeConfig config = withMockedInterceptor(ctx);
        ConfigValue actual = config.getConfigValue("");
        assertNotNull(actual);
        assertEquals("", actual.getName(), "Name should be the empty string");
        assertNull(actual.getValue());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_nullArgument_propagatesException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // The contract does not guard against null; a NPE (or similar) is expected
        assertThrows(RuntimeException.class, () -> config.getConfigValue(null), "Calling getConfigValue(null) should result in a runtime exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_interceptorReturnsFullyPopulatedConfigValue() throws Exception {
        // Build a ConfigValue with all fields populated using the builder
        ConfigValue expected = ConfigValue.builder().withName("db.url").withValue("jdbc:h2:mem:test").withSourceName("TestSource").withSourceOrdinal(500).build();
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed("db.url")).thenReturn(expected);
        SmallRyeConfig config = withMockedInterceptor(ctx);
        ConfigValue actual = config.getConfigValue("db.url");
        assertSame(expected, actual, "The fully populated ConfigValue must be returned unchanged");
        assertEquals("TestSource", actual.getSourceName());
        assertEquals(500, actual.getSourceOrdinal());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_nameWithWhitespace_preservesWhitespace() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        ConfigValue cv = config.getConfigValue("  server.port  ");
        assertNotNull(cv);
        assertEquals("  server.port  ", cv.getName(), "Whitespace must be preserved in the ConfigValue name");
        assertNull(cv.getValue(), "No value exists for the whitespace‑laden key");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_indexedPropertyName_fallback() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("servers[0].host", "localhost")).build();
        ConfigValue cv = config.getConfigValue("servers[0].host");
        assertNotNull(cv);
        assertEquals("servers[0].host", cv.getName());
        assertEquals("localhost", cv.getValue());
        // When the property does not exist, the name must still be preserved
        ConfigValue missing = config.getConfigValue("servers[1].host");
        assertNotNull(missing);
        assertEquals("servers[1].host", missing.getName());
        assertNull(missing.getValue());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_interceptorThrowsRuntimeException() throws Exception {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed("faulty.property")).thenThrow(new IllegalStateException("boom"));
        SmallRyeConfig config = withMockedInterceptor(ctx);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getConfigValue("faulty.property"));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_nameWithUnicode_preservesName() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("café.ménu", "coffee")).build();
        ConfigValue cv = config.getConfigValue("café.ménu");
        assertNotNull(cv);
        assertEquals("café.ménu", cv.getName());
        assertEquals("coffee", cv.getValue());
        ConfigValue missing = config.getConfigValue("café.unknown");
        assertNotNull(missing);
        assertEquals("café.unknown", missing.getName());
        assertNull(missing.getValue());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_nullNameInterceptorReturnsNull_throwsBuilderException() throws Exception {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(null)).thenReturn(null);
        SmallRyeConfig config = withMockedInterceptor(ctx);
        // ConfigValue.builder().withName(null) throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> config.getConfigValue(null), "Builder should reject a null name and throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_interceptorThrowsConfigException() throws Exception {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed("invalid.property")).thenThrow(new ConfigException("invalid format"));
        SmallRyeConfig config = withMockedInterceptor(ctx);
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getConfigValue("invalid.property"));
        assertEquals("invalid format", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_nullInterceptorChain_throwsNPE() throws Exception {
        // Mock ConfigSources to return a null interceptor chain
        Class<?> configSourcesClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
        Object mockedSources = mock(configSourcesClass);
        // Use reflection to set the interceptorChain field to null
        Field icField = mockedSources.getClass().getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        icField.set(mockedSources, null);
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Inject the mocked ConfigSources
        Field f = SmallRyeConfig.class.getDeclaredField("configSources");
        f.setAccessible(true);
        f.set(config, mockedSources);
        assertThrows(NullPointerException.class, () -> config.getConfigValue("any.property"), "Calling proceed on a null interceptor chain should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConfigValue_nullConfigSourcesField_throwsNPE() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Nullify the internal configSources field
        Field f = SmallRyeConfig.class.getDeclaredField("configSources");
        f.setAccessible(true);
        f.set(config, null);
        assertThrows(NullPointerException.class, () -> config.getConfigValue("any.property"), "Accessing configSources when it is null should result in NPE");
    }
}