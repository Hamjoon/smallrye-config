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

        // Explicitly enable system sources (no‑op if already enabled) and verify the flag remains true
        builder.addSystemSources();
        assertTrue("addSystemSources should remain true after explicit enable", builder.isAddSystemSources());
    }
}
