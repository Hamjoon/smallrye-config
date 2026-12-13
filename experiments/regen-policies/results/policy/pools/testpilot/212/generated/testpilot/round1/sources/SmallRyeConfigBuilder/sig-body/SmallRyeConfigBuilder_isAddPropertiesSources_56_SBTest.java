package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddPropertiesSources_56_SBTest {

    @Test
    public void testIsAddPropertiesSources() {
        // By default the builder should add properties sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("addPropertiesSources should be true by default", builder.isAddPropertiesSources());

        // Disable adding properties sources and verify the flag changes
        builder.addPropertiesSources(false);
        assertFalse("addPropertiesSources should be false after disabling it", builder.isAddPropertiesSources());

        // Re‑enable and verify again
        builder.addPropertiesSources(true);
        assertTrue("addPropertiesSources should be true after re‑enabling it", builder.isAddPropertiesSources());
    }
}
