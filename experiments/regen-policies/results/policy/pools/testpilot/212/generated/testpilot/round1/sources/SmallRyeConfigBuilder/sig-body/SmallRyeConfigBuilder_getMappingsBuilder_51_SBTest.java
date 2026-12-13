package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getMappingsBuilder_51_SBTest {

    @Test
    public void testGetMappingsBuilder() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the mappings builder for the first time
        Object first = builder.getMappingsBuilder();
        assertNotNull("The mappings builder should not be null", first);

        // Find the inner class named MappingBuilder via reflection
        Class<?> mappingBuilderClass = null;
        for (Class<?> inner : SmallRyeConfigBuilder.class.getDeclaredClasses()) {
            if ("MappingBuilder".equals(inner.getSimpleName())) {
                mappingBuilderClass = inner;
                break;
            }
        }
        assertNotNull("MappingBuilder inner class should exist", mappingBuilderClass);
        assertTrue("Returned object should be an instance of MappingBuilder",
                mappingBuilderClass.isInstance(first));

        // Retrieve the mappings builder a second time and verify it is the same instance
        Object second = builder.getMappingsBuilder();
        assertSame("Subsequent calls should return the same MappingBuilder instance", first, second);
    }
}
