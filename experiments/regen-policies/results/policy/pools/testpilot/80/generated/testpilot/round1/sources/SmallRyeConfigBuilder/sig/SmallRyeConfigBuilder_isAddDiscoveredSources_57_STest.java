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

        // Disable adding discovered sources and verify the flag changes
        builder.addDiscoveredSources(false);
        assertFalse("After disabling, should not add discovered sources", builder.isAddDiscoveredSources());

        // Re‑enable and verify again
        builder.addDiscoveredSources(true);
        assertTrue("After re‑enabling, should add discovered sources again", builder.isAddDiscoveredSources());
    }
}
