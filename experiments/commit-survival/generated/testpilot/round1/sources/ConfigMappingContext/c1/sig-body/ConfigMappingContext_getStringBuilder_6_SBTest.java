package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingContext_getStringBuilder_6_SBTest {

    @Test
    public void testGetStringBuilder() {
        // Create a new ConfigMappingContext instance.
        // The class provides a public no‑arg constructor in the current SmallRye Config version.
        ConfigMappingContext context = new ConfigMappingContext();

        // The first call must return a non‑null StringBuilder.
        StringBuilder sb1 = context.getStringBuilder();
        assertNotNull("StringBuilder should not be null", sb1);

        // Subsequent calls must return the same instance.
        StringBuilder sb2 = context.getStringBuilder();
        assertSame("Subsequent calls must return the same StringBuilder instance", sb1, sb2);

        // Mutating the builder through one reference must be visible through the other.
        sb1.append("hello");
        assertEquals("Mutations must be reflected on the same instance", "hello", sb2.toString());

        // Further mutation via the second reference.
        sb2.append(" world");
        assertEquals("Combined mutations must be reflected", "hello world", sb1.toString());
    }
}
