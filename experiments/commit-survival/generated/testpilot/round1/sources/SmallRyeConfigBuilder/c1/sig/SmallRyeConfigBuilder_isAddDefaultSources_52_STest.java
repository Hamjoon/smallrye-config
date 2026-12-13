package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_52_STest {

    @Test
    public void testIsAddDefaultSources() {
        // By default the builder should add the default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default sources", builder.isAddDefaultSources());

        // Disable the addition of default sources
        builder.addDefaultSources(false);
        assertFalse("After disabling, should not add default sources", builder.isAddDefaultSources());

        // Re‑enable the addition of default sources
        builder.addDefaultSources(true);
        assertTrue("After re‑enabling, should add default sources again", builder.isAddDefaultSources());
    }
}
