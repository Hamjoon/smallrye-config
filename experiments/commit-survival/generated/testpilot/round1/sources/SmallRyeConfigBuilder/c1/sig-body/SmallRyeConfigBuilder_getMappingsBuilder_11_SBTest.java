package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappingProvider;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getMappingsBuilder_11_SBTest {

    @Test
    public void testGetMappingsBuilder() {
        // Create a new builder instance
        SmallRyeConfigBuilder configBuilder = new SmallRyeConfigBuilder();

        // Retrieve the mappings builder for the first time
        ConfigMappingProvider.Builder first = configBuilder.getMappingsBuilder();
        assertNotNull("The first mappings builder should not be null", first);

        // Retrieve the mappings builder a second time
        ConfigMappingProvider.Builder second = configBuilder.getMappingsBuilder();
        assertNotNull("The second mappings builder should not be null", second);

        // Both calls should return the same instance
        assertSame("Subsequent calls to getMappingsBuilder() must return the same instance", first, second);
    }
}
