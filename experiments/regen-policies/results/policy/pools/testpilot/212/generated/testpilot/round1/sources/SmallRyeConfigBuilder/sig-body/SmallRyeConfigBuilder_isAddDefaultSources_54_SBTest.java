package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_54_SBTest {

    @Test
    public void testIsAddDefaultSources() {
        // Create a new builder – by default it should add the default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default addDefaultSources should be true", builder.isAddDefaultSources());

        // Disable the addition of default sources and verify the flag changes
        builder.addDefaultSources(false);
        assertFalse("After disabling, addDefaultSources should be false", builder.isAddDefaultSources());

        // Re‑enable the addition of default sources and verify again
        builder.addDefaultSources(true);
        assertTrue("After re‑enabling, addDefaultSources should be true", builder.isAddDefaultSources());
    }
}
