package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigMappingContext_getNameBuilder_8_STest {

    @Test
    public void testGetNameBuilder() {
        // Create minimal mocks for the required constructor arguments.
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        SmallRyeConfigBuilder.MappingBuilder mappingBuilder = mock(SmallRyeConfigBuilder.MappingBuilder.class);

        // The constructor now receives the correct two arguments.
        ConfigMappingContext context = new ConfigMappingContext(config, mappingBuilder);

        // First call should return a non‑null StringBuilder.
        StringBuilder firstBuilder = context.getNameBuilder();
        assertNotNull("The name builder should not be null", firstBuilder);
        assertEquals("The name builder should be initially empty", 0, firstBuilder.length());

        // Subsequent calls should return the same instance (the builder is cached inside the context).
        StringBuilder secondBuilder = context.getNameBuilder();
        assertSame("Subsequent calls should return the same StringBuilder instance", firstBuilder, secondBuilder);

        // Modifying the builder should be reflected when retrieved again.
        firstBuilder.append("test");
        StringBuilder thirdBuilder = context.getNameBuilder();
        assertEquals("The builder should retain modifications", "test", thirdBuilder.toString());
    }
}
