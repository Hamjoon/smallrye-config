package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingContext_getNameBuilder_8_STest {

    @Test
    public void testGetNameBuilder() {
        // The public constructor of ConfigMappingContext allows null arguments for the purpose of this test.
        ConfigMappingContext context = new ConfigMappingContext(null, null, null, null);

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
