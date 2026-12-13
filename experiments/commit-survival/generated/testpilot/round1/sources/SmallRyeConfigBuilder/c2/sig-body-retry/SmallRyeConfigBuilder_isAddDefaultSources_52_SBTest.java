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

        // Explicitly request default sources (no‑arg method)
        builder.addDefaultSources();
        assertTrue("After calling addDefaultSources(), should still add default sources", builder.isAddDefaultSources());

        // The builder does not provide a way to disable default sources via a boolean flag,
        // so we only verify that the flag remains true after the explicit call.
    }
}
