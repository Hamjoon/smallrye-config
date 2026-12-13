package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_52_SBTest {

    @Test
    public void testIsAddDefaultSources() {
        // By default the builder should add default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDefaultSources());

        // Disable default sources explicitly
        builder.addDefaultSources(false);
        assertFalse("After disabling, should be false", builder.isAddDefaultSources());

        // Re‑enable default sources explicitly
        builder.addDefaultSources(true);
        assertTrue("After re‑enabling, should be true", builder.isAddDefaultSources());
    }
}
