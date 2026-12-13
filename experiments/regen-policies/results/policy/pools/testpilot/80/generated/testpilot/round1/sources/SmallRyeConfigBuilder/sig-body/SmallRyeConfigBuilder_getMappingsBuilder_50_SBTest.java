package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getMappingsBuilder_50_SBTest {

    @Test
    public void testGetMappingsBuilder() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the mappings builder for the first time
        SmallRyeConfigBuilder.MappingBuilder first = builder.getMappingsBuilder();
        assertNotNull("The first call to getMappingsBuilder() should not return null", first);

        // Retrieve the mappings builder a second time
        SmallRyeConfigBuilder.MappingBuilder second = builder.getMappingsBuilder();
        assertNotNull("The second call to getMappingsBuilder() should not return null", second);

        // Both calls must return the same instance (the builder holds a single MappingBuilder)
        assertSame("Subsequent calls to getMappingsBuilder() must return the same instance",
                first, second);
    }
}
