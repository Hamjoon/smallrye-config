package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingContext_getStringBuilder_6_SBTest {

    @Test
    public void testGetStringBuilder() {
        // ConfigMappingContext now requires three arguments:
        //   - a SmallRyeConfig instance (can be null for this test)
        //   - a map of prefix to list of mapping classes
        //   - a map of prefix to a map of property name to a set of aliases
        // For the purpose of this test we only need a functional instance, so we pass
        // null and empty immutable maps.
        ConfigMappingContext context = new ConfigMappingContext(
                null,
                Collections.emptyMap(),
                Collections.emptyMap()
        );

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
