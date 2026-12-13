package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
// added import
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigValue_Test {

    private static SmallRyeConfig configWithValue;

    private SmallRyeConfig configWithoutValue;

    @BeforeAll
    static void setupBeforeAll() {
        // Build a config that contains a known property.
        configWithValue = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh config for each test that does NOT contain the property.
        configWithoutValue = new SmallRyeConfigBuilder().withSources(config("other.prop", "5678")).build();
    }

    /**
     * Helper that creates a {@link SmallRyeConfig} instance whose private
     * {@code configSources} field is replaced by a mock that returns the
     * supplied {@code interceptorChain} mock.
     */
    private SmallRyeConfig createConfigWithMockChain(ConfigSourceInterceptorContext interceptorChain) throws Exception {
        // Build a minimal config – the real sources are irrelevant because we replace the whole ConfigSources object.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        // Obtain the private inner class {@code SmallRyeConfig.ConfigSources}
        Class<?> configSourcesClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
        // The constructor of ConfigSources (in the current SmallRyeConfig implementation) is:
        // ConfigSources(List<ConfigSource> sources, ConfigSourceInterceptorContext interceptorChain)
        Constructor<?> ctor = configSourcesClass.getDeclaredConstructor(java.util.List.class, ConfigSourceInterceptorContext.class);
        ctor.setAccessible(true);
        // Create an instance with an empty source list and the supplied interceptor chain.
        Object configSourcesInstance = ctor.newInstance(Collections.emptyList(), interceptorChain);
        // Inject the instance via reflection.
        Field field = SmallRyeConfig.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(cfg, configSourcesInstance);
        return cfg;
    }

    /**
     * Creates a minimal {@link ConfigSource} that contains a single property.
     */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Updated to match the current ConfigSource contract (returns Set<String>)
            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getConfigValue_existingProperty_returnsConfigValueWithValue() {
        ConfigValue cv = configWithValue.getConfigValue("my.prop");
        assertNotNull(cv, "ConfigValue should never be null");
        assertEquals("my.prop", cv.getName(), "ConfigValue name must match the requested property");
        assertEquals("1234", cv.getValue(), "ConfigValue should contain the configured value");
    }

    @Test
    void getConfigValue_missingProperty_returnsConfigValueWithNullValue() {
        ConfigValue cv = configWithoutValue.getConfigValue("non.existent");
        assertNotNull(cv, "Even for missing properties a ConfigValue instance must be returned");
        assertEquals("non.existent", cv.getName(), "Name should be the requested property");
        assertNull(cv.getValue(), "Value must be null when the property is not present");
    }

    @Test
    void getConfigValue_nullName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> configWithValue.getConfigValue(null));
    }

    @Test
    void getConfigValue_emptyName_behaviourDependsOnSources() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("", "emptyKeyValue")).build();
        ConfigValue cv = cfg.getConfigValue("");
        assertNotNull(cv);
        assertEquals("", cv.getName());
        assertEquals("emptyKeyValue", cv.getValue());
    }

    @Test
    void getConfigValue_existingValue_mockedInterceptor_returnsSameConfigValue() throws Exception {
        ConfigValue expected = ConfigValue.builder().withName("my.prop").withValue("someValue").build();
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("my.prop")).thenReturn(expected);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue actual = cfg.getConfigValue("my.prop");
        assertSame(expected, actual, "The ConfigValue returned by the interceptor should be returned unchanged");
    }

    @Test
    void getConfigValue_missingValue_mockedInterceptor_returnsBuilderCreatedConfigValue() throws Exception {
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("missing.prop")).thenReturn(null);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue cv = cfg.getConfigValue("missing.prop");
        assertNotNull(cv);
        assertEquals("missing.prop", cv.getName());
        assertNull(cv.getValue(), "When the interceptor returns null the builder creates a ConfigValue with a null value");
    }

    @Test
    void getConfigValue_nullName_mockedInterceptor_throwsNPE() throws Exception {
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed(null)).thenThrow(NullPointerException.class);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        assertThrows(NullPointerException.class, () -> cfg.getConfigValue(null));
    }

    @Test
    void getConfigValue_emptyStringName_mockedInterceptor_returnsBuilderCreatedConfigValue() throws Exception {
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("")).thenReturn(null);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue cv = cfg.getConfigValue("");
        assertNotNull(cv);
        assertEquals("", cv.getName());
        assertNull(cv.getValue());
    }

    @Test
    void getConfigValue_whitespaceName_mockedInterceptor_returnsExactConfigValue() throws Exception {
        String nameWithSpaces = "  my.prop  ";
        ConfigValue expected = ConfigValue.builder().withName(nameWithSpaces).withValue("trimmedValue").build();
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed(nameWithSpaces)).thenReturn(expected);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue actual = cfg.getConfigValue(nameWithSpaces);
        assertSame(expected, actual);
    }

    @Test
    void getConfigValue_specialCharactersName_mockedInterceptor_returnsExactConfigValue() throws Exception {
        String specialName = "my.prop!@#%&*()_+";
        ConfigValue expected = ConfigValue.builder().withName(specialName).withValue("specialValue").build();
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed(specialName)).thenReturn(expected);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue actual = cfg.getConfigValue(specialName);
        assertSame(expected, actual);
    }

    @Test
    void getConfigValue_unicodeName_mockedInterceptor_returnsExactConfigValue() throws Exception {
        String unicodeName = "属性.测试";
        ConfigValue expected = ConfigValue.builder().withName(unicodeName).withValue("unicodeValue").build();
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed(unicodeName)).thenReturn(expected);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue actual = cfg.getConfigValue(unicodeName);
        assertSame(expected, actual);
    }

    @Test
    void getConfigValue_veryLongName_mockedInterceptor_returnsBuilderCreatedConfigValue() throws Exception {
        String longName = "aVeryLongPropertyNameThatExceedsTypicalLengthsAndIsUsedToTestBoundaryConditionsInTheConfigSystem";
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed(longName)).thenReturn(null);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue cv = cfg.getConfigValue(longName);
        assertNotNull(cv);
        assertEquals(longName, cv.getName());
        assertNull(cv.getValue());
    }

    @Test
    void getConfigValue_interceptorReturnsConfigValueWithNullValue_returnsSameInstance() throws Exception {
        ConfigValue expected = ConfigValue.builder().withName("null.value.prop").build();
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("null.value.prop")).thenReturn(expected);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue actual = cfg.getConfigValue("null.value.prop");
        assertSame(expected, actual, "When the interceptor returns a ConfigValue (even with null value) the method must not create a new one");
    }

    @Test
    void getConfigValue_interceptorReturnsConfigValueWithDifferentName_returnsExactInstance() throws Exception {
        ConfigValue alias = ConfigValue.builder().withName("alias.prop").withValue("aliasValue").build();
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("original.prop")).thenReturn(alias);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue actual = cfg.getConfigValue("original.prop");
        assertSame(alias, actual);
        assertEquals("alias.prop", actual.getName());
    }

    @Test
    void getConfigValue_interceptorThrowsRuntimeException_propagates() throws Exception {
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("exception.prop")).thenThrow(new RuntimeException("boom"));
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cfg.getConfigValue("exception.prop"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getConfigValue_interceptorReturnsReservedProperty_configOrdinal() throws Exception {
        ConfigValue expected = ConfigValue.builder().withName("config_ordinal").withValue("100").build();
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("config_ordinal")).thenReturn(expected);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigValue actual = cfg.getConfigValue("config_ordinal");
        assertSame(expected, actual);
    }

    @Test
    void getConfigValue_nullInterceptorChain_throwsNPE() throws Exception {
        // Create a mock ConfigSources that returns a null interceptor chain.
        Class<?> configSourcesClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
        Constructor<?> ctor = configSourcesClass.getDeclaredConstructor(java.util.List.class, ConfigSourceInterceptorContext.class);
        ctor.setAccessible(true);
        Object mockConfigSources = ctor.newInstance(Collections.emptyList(), null);
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Field field = SmallRyeConfig.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(cfg, mockConfigSources);
        assertThrows(NullPointerException.class, () -> cfg.getConfigValue("any.prop"));
    }

    @Test
    void getConfigValue_interceptorThrowsConfigException_propagates() throws Exception {
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("exception.prop")).thenThrow(new ConfigException("config error"));
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        ConfigException ex = assertThrows(ConfigException.class, () -> cfg.getConfigValue("exception.prop"));
        assertEquals("config error", ex.getMessage());
    }

    @Test
    void getConfigValue_interceptorThrowsError_propagates() throws Exception {
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("error.prop")).thenThrow(new AssertionError("assertion failure"));
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        AssertionError err = assertThrows(AssertionError.class, () -> cfg.getConfigValue("error.prop"));
        assertEquals("assertion failure", err.getMessage());
    }

    @Test
    void getConfigValue_invalidNameBuilderRejects_throwsIllegalArgumentException() throws Exception {
        ConfigSourceInterceptorContext mockChain = mock(ConfigSourceInterceptorContext.class);
        when(mockChain.proceed("\u0000invalid")).thenReturn(null);
        SmallRyeConfig cfg = createConfigWithMockChain(mockChain);
        assertThrows(IllegalArgumentException.class, () -> cfg.getConfigValue("\u0000invalid"));
    }
}