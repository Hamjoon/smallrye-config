package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddPropertiesSources_55_STest {

    @Test
    public void testIsAddPropertiesSources() {
        // By default the builder should add properties sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should add properties sources", builder.isAddPropertiesSources());

        // Explicitly disable adding properties sources
        builder.addPropertiesSources(false);
        assertFalse("After disabling, should not add properties sources", builder.isAddPropertiesSources());

        // Re‑enable and verify the flag flips back
        builder.addPropertiesSources(true);
        assertTrue("After re‑enabling, should add properties sources again", builder.isAddPropertiesSources());
    }
}
