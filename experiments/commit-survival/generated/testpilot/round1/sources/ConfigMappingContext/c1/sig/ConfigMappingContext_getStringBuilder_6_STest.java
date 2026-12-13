package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingContext_getStringBuilder_6_STest {

    @Test
    public void testGetStringBuilder() {
        // The public constructor of ConfigMappingContext accepts three arguments:
        // ConfigMapping, Config and a parent ConfigMappingContext.
        // Passing nulls is allowed for the purpose of this unit‑test because the
        // getStringBuilder() implementation does not depend on those fields.
        ConfigMappingContext context = new ConfigMappingContext(null, null, null);

        // First call must return a non‑null StringBuilder that is initially empty.
        StringBuilder sb1 = context.getStringBuilder();
        assertNotNull("StringBuilder should not be null", sb1);
        assertEquals("StringBuilder should be empty on first use", 0, sb1.length());

        // Subsequent calls must return the *same* instance (the context re‑uses it).
        StringBuilder sb2 = context.getStringBuilder();
        assertSame("Subsequent calls must return the same StringBuilder instance", sb1, sb2);

        // Mutating the builder should be visible on the next call.
        sb1.append("test");
        StringBuilder sb3 = context.getStringBuilder();
        assertSame("The builder instance must stay the same after mutation", sb1, sb3);
        assertEquals("Content appended to the builder must be retained", "test", sb3.toString());
    }
}
