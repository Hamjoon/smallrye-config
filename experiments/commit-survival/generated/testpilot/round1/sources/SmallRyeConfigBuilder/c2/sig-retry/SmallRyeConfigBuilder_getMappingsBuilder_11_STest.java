package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getMappingsBuilder_11_STest {

    @ConfigMapping(prefix = "dummy")
    public interface DummyConfig {
        String hello();
    }

    @Test
    public void testGetMappingsBuilder() {
        // Create a new builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the mappings builder for the first time
        ConfigMappingProvider.Builder mappingsBuilder1 = builder.getMappingsBuilder();
        assertNotNull("First call to getMappingsBuilder() should not return null", mappingsBuilder1);

        // Retrieve the mappings builder a second time and verify it is the same instance
        ConfigMappingProvider.Builder mappingsBuilder2 = builder.getMappingsBuilder();
        assertSame("Subsequent calls to getMappingsBuilder() should return the same instance",
                mappingsBuilder1, mappingsBuilder2);

        // Register a dummy config mapping via the SmallRyeConfigBuilder API
        // (the Builder returned by getMappingsBuilder() does not expose an addMapping method in the current API)
        builder.withMapping(DummyConfig.class);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that the mapping is available in the resulting config
        DummyConfig dummy = config.getConfigMapping(DummyConfig.class);
        assertNotNull("The DummyConfig mapping should be present after building the config", dummy);

        // No property source has been supplied for the prefix, so the value should be null
        assertNull("The property 'hello' should be null when no source is provided", dummy.hello());
    }
}
