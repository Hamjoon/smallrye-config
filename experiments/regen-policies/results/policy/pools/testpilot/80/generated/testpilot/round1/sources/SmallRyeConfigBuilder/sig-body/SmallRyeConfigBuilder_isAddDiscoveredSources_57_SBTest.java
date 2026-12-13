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

        // Disable adding discovered sources via the public API
        builder.addDiscoveredSources(false);
        assertFalse("After disabling, should not add discovered sources", builder.isAddDiscoveredSources());

        // Re‑enable and verify the flag flips back
        builder.addDiscoveredSources(true);
        assertTrue("After re‑enabling, should add discovered sources again", builder.isAddDiscoveredSources());
    }
}
