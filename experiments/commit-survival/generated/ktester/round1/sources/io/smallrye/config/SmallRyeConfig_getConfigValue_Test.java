package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.ConfigValue;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.anyString;
import java.util.Collections;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
// import org.eclipse.microprofile.config.ConfigException;
// import org.eclipse.microprofile.config.ConfigException;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConfigValue_Test {

    private SmallRyeConfig config;

    //     @BeforeEach
    void setupBeforeEach() {
        // Build a config with a single known property
        config = new SmallRyeConfigBuilder().withSources(config("my.key", "myValue")).build();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        config = null;
    }

    /**
     * Helper that creates a simple {@link ConfigSource} exposing a single key/value pair.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return key.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void getConfigValue_existingProperty_returnsValue() {
        ConfigValue cv = config.getConfigValue("my.key");
        assertNotNull(cv, "ConfigValue should never be null");
        assertEquals("my.key", cv.getName(), "ConfigValue name must match the requested key");
        assertEquals("myValue", cv.getValue(), "ConfigValue should contain the configured value");
    }

    @Test
    void getConfigValue_missingProperty_returnsEmptyConfigValue() {
        ConfigValue cv = config.getConfigValue("missing.key");
        assertNotNull(cv, "Even for missing keys a ConfigValue instance must be returned");
        assertEquals("missing.key", cv.getName(), "Name must be the requested key");
        assertNull(cv.getValue(), "Value must be null for a missing property");
    }

    @Test
    void getConfigValue_nullKey_throwsNPE() {
        // The contract of SmallRyeConfig does not allow null keys; the underlying
        // interceptor chain will throw a NullPointerException.
        assertThrows(NullPointerException.class, () -> config.getConfigValue(null));
    }

    @Test
    void getConfigValue_emptyString_throwsIllegalArgumentException() {
        // An empty property name is illegal – the ConfigValue builder validates the name.
        assertThrows(IllegalArgumentException.class, () -> config.getConfigValue(""));
    }

    @Test
    void getConfigValue_interceptorThrowsConfigException_propagates() throws Exception {
        // --------------------------------------------------------------
        // Arrange: mock the interceptor chain to throw ConfigException.
        // --------------------------------------------------------------
        ConfigSourceInterceptorContext chainMock = mock(ConfigSourceInterceptorContext.class);
        when(chainMock.proceed(anyString())).thenThrow(new ConfigException("forced exception from interceptor"));
        // Inject the mock chain into the private ConfigSources instance via reflection
        Field configSourcesField = SmallRyeConfig.class.getDeclaredField("configSources");
        configSourcesField.setAccessible(true);
        Object configSources = configSourcesField.get(config);
        Field interceptorChainField = configSources.getClass().getDeclaredField("interceptorChain");
        interceptorChainField.setAccessible(true);
        interceptorChainField.set(configSources, chainMock);
        // --------------------------------------------------------------
        // Act & Assert: the ConfigException must propagate unchanged.
        // --------------------------------------------------------------
        ConfigException thrown = assertThrows(ConfigException.class, () -> config.getConfigValue("any.property"), "ConfigException from interceptor should be re‑thrown");
        assertEquals("forced exception from interceptor", thrown.getMessage(), "Exception message should match the one thrown by the interceptor");
    }
}