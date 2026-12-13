package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddSystemSources_54_STest {

    @Test
    public void testIsAddSystemSources() {
        // By default the builder should add system sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should add system sources", builder.isAddSystemSources());

        // Disable adding system sources and verify the flag changes
        builder.addSystemSources(false);
        assertFalse("After disabling, should not add system sources", builder.isAddSystemSources());

        // Re‑enable and verify again
        builder.addSystemSources(true);
        assertTrue("After re‑enabling, should add system sources again", builder.isAddSystemSources());
    }
}
