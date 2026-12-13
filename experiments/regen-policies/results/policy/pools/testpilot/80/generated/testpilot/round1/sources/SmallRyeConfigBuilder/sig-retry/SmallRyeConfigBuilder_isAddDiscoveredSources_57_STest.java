package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_57_STest {

    @Test
    public void testIsAddDiscoveredSources() {
        // By default the builder should add discovered sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add discovered sources", builder.isAddDiscoveredSources());

        // The current SmallRyeConfigBuilder API only provides a no‑arg method to enable
        // discovered sources. Calling it explicitly should leave the flag set to true.
        builder.addDiscoveredSources();
        assertTrue("After calling addDiscoveredSources(), the flag should still be true",
                builder.isAddDiscoveredSources());

        // In this version there is no public API to disable discovered sources,
        // so we simply verify that the flag remains true after the explicit enable call.
    }
}
