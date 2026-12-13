package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests {@link ConfigMappingProvider#mapConfiguration(SmallRyeConfig)} using a real
 * {@link SmallRyeConfig} instance.  The test builds a minimal configuration that
 * contains a {@code @ConfigMapping} annotated interface and verifies that the
 * provider returns the expected mapping information.
 */
public class ConfigMappingProvider_mapConfiguration_2_STest {

    /**
     * A dummy config‑mapping interface.  The {@code @ConfigMapping} annotation
     * is required for the {@link SmallRyeConfigBuilder} to discover the mapping.
     */
    @io.smallrye.config.ConfigMapping(prefix = "dummy.prefix")
    interface DummyConfig {
        // a single property – the actual value is irrelevant for the test
        String value();
    }

    @Test
    public void testMapConfiguration() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig that knows about DummyConfig
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                // register the mapping interface
                .addMapping(DummyConfig.class)
                // add a simple in‑memory config source so the config is not empty
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        // provide a property that matches the mapping prefix
                        return Collections.singletonMap("dummy.prefix.value", "test");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return getProperties().get(propertyName);
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 275;
                    }
                })
                .build();

        // -----------------------------------------------------------------
        // 2. Invoke the method under test
        // -----------------------------------------------------------------
        // ConfigMappingProvider cannot be instantiated directly; it must be built.
        ConfigMappingProvider provider = ConfigMappingProvider.builder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);

        // -----------------------------------------------------------------
        // 3. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the DummyConfig key", result.containsKey(DummyConfig.class));

        Map<String, ConfigMappingObject> inner = result.get(DummyConfig.class);
        assertNotNull("Inner map for DummyConfig must not be null", inner);
        assertTrue("Inner map must contain the expected prefix", inner.containsKey("dummy.prefix"));

        ConfigMappingObject mappingObject = inner.get("dummy.prefix");
        assertNotNull("Mapping object for the prefix must not be null", mappingObject);
        // The concrete type of ConfigMappingObject is internal; we only assert that it implements the interface.
        assertTrue("Mapping object must be a ConfigMappingObject", mappingObject instanceof ConfigMappingObject);
    }
}
