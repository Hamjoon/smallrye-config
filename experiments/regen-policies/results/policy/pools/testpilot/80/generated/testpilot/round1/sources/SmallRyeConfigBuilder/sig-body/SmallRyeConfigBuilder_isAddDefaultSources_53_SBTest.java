package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_53_SBTest {

    @Test
    public void testIsAddDefaultSources() {
        // Create a new builder – by default it should add default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default sources", builder.isAddDefaultSources());

        // Disable adding default sources and verify the flag changes
        builder.addDefaultSources(false);
        assertFalse("After disabling, should not add default sources", builder.isAddDefaultSources());

        // Re‑enable adding default sources and verify the flag changes back
        builder.addDefaultSources(true);
        assertTrue("After re‑enabling, should add default sources again", builder.isAddDefaultSources());
    }
}
