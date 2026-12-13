package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_57_SBTest {

    @Test
    public void testIsAddDiscoveredSources() {
        // By default the builder should add discovered sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add discovered sources", builder.isAddDiscoveredSources());

        // The builder only provides a no‑arg method to enable discovered sources.
        // Invoking it should leave the flag true (it is already true by default).
        builder.addDiscoveredSources();
        assertTrue("After calling addDiscoveredSources(), the flag should still be true",
                builder.isAddDiscoveredSources());
    }
}
