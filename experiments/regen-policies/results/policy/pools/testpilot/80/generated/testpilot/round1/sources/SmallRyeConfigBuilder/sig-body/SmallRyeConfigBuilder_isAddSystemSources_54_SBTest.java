package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddSystemSources_54_SBTest {

    @Test
    public void testIsAddSystemSources() {
        // By default the builder should add system sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("addSystemSources should be true by default", builder.isAddSystemSources());

        // Disable adding system sources and verify the flag changes
        builder.addSystemSources(false);
        assertFalse("addSystemSources should be false after disabling", builder.isAddSystemSources());

        // Re‑enable and verify again
        builder.addSystemSources(true);
        assertTrue("addSystemSources should be true after re‑enabling", builder.isAddSystemSources());
    }
}
