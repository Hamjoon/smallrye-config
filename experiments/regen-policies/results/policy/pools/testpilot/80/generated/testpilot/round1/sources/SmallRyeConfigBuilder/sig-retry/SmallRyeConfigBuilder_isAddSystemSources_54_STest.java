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

        // Explicitly add system sources (the only available API) and verify the flag stays true
        builder.addSystemSources();
        assertTrue("After calling addSystemSources(), should still add system sources", builder.isAddSystemSources());

        // The builder does not provide a direct API to disable system sources in this version,
        // so we only verify that the flag remains true after the explicit call.
    }
}
