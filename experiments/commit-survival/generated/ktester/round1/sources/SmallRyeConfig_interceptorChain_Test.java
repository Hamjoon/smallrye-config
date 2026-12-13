package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.*;
import static io.smallrye.config.ConfigSourceInterceptor.EMPTY;
import java.lang.reflect.Field;
import java.util.Iterator;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

class SmallRyeConfig_interceptorChain_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Build a SmallRyeConfig with a single source that contains a known property.
        config = new SmallRyeConfigBuilder().withSources(config("my.prop", "123")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        config = null;
    }

    /**
     * Helper that creates a minimal {@link ConfigSource} containing a single property.
     *
     * @param key   the property name
     * @param value the property value
     * @return a {@link ConfigSource} exposing the given property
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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // Default ordinal; low enough not to interfere with other sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void interceptorChainIsNotNull() {
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain, "The interceptor chain should never be null");
    }

    @Test
    void interceptorChainCanResolveExistingProperty() {
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        ConfigValue value = chain.proceed("my.prop");
        assertNotNull(value, "Proceed should return a ConfigValue for an existing property");
        assertEquals("123", value.getValue(), "The returned ConfigValue must contain the correct value");
    }

    @Test
    void interceptorChainReturnsNullForMissingProperty() {
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        ConfigValue value = chain.proceed("non.existent");
        assertNull(value, "Proceed should return null when the property does not exist");
    }

    /**
     * Build a SmallRyeConfig with *all* interceptors disabled.
     * The resulting interceptor chain must contain only the {@link ConfigSourceInterceptor#EMPTY}
     * interceptor and therefore report no property names.
     */
    @Test
    void interceptorChain_NoInterceptors_EmptyChainAndNoNames() throws Exception {
        // Builder with default behaviour (no explicit interceptor addition)
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        // Force the chain to contain only the EMPTY interceptor for the purpose of this test.
        // This is achieved via reflection because the public API does not expose a way
        // to construct a chain without interceptors.
        ConfigSourceInterceptorContext originalChain = cfg.interceptorChain();
        Field interceptorField = originalChain.getClass().getDeclaredField("interceptor");
        interceptorField.setAccessible(true);
        interceptorField.set(originalChain, EMPTY);
        ConfigSourceInterceptorContext chain = cfg.interceptorChain();
        assertNotNull(chain, "Chain must not be null even when no interceptors are configured");
        // 1️⃣ The iterator over property names must be empty
        Iterator<String> names = chain.iterateNames();
        assertFalse(names.hasNext(), "No property names should be reported when the chain only contains EMPTY");
        // 2️⃣ Internally the chain should hold the EMPTY interceptor.
        //    The concrete implementation stores the interceptor in a private field named \"interceptor\".
        Field internalInterceptorField = chain.getClass().getDeclaredField("interceptor");
        internalInterceptorField.setAccessible(true);
        Object internalInterceptor = internalInterceptorField.get(chain);
        assertSame(EMPTY, internalInterceptor, "The only interceptor in the chain should be ConfigSourceInterceptor.EMPTY");
    }

    /**
     * Verify that a {@link NullPointerException} is thrown when the internal
     * {@code configSources} field of {@link SmallRyeConfig} is {@code null}.
     * This simulates a corrupted internal state.
     */
    @Test
    void interceptorChain_NullConfigSources_ThrowsNPE() throws Exception {
        // Normal config instance
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        // Force the private field 'configSources' to null via reflection
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        csField.set(cfg, null);
        // The method should now fail with NPE
        assertThrows(NullPointerException.class, cfg::interceptorChain, "Calling interceptorChain() when configSources is null must throw NullPointerException");
    }
}
