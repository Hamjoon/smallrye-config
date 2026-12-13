package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_52_SBTest {

    @Test
    public void testIsAddDefaultSources() {
        // By default the builder should add default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default sources", builder.isAddDefaultSources());

        // Disable adding default sources
        builder.addDefaultSources(false);
        assertFalse("After disabling, should not add default sources", builder.isAddDefaultSources());

        // Re‑enable adding default sources
        builder.addDefaultSources(true);
        assertTrue("After re‑enabling, should add default sources again", builder.isAddDefaultSources());
    }
}
