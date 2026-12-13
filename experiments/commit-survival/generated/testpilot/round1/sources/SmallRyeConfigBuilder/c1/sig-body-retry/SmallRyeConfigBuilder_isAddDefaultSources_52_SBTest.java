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

        // Explicitly add default sources (no‑op if already added)
        builder.addDefaultSources();
        assertTrue("After explicit add, should still be true", builder.isAddDefaultSources());

        // The current SmallRyeConfigBuilder API does not provide a method to
        // disable default sources, so the flag remains true. If a disabling
        // method is added in the future, this test can be extended accordingly.
    }
}
