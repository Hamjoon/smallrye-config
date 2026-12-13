package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_58_STest {

    @Test
    public void testIsAddDiscoveredSources() {
        // By default the builder should add discovered sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("By default SmallRyeConfigBuilder should add discovered sources",
                builder.isAddDiscoveredSources());

        // The only available API to influence this flag is the no‑arg addDiscoveredSources()
        // which enables (or re‑enables) the behaviour. Calling it should leave the flag true.
        builder.addDiscoveredSources();
        assertTrue("After calling addDiscoveredSources() the flag must still be true",
                builder.isAddDiscoveredSources());
    }
}
