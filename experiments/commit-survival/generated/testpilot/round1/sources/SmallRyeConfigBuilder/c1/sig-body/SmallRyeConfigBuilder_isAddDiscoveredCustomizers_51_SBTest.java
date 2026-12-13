package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_51_SBTest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // By default the builder should add discovered customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredCustomizers());

        // When explicitly disabled, the flag must reflect the change
        builder.addDiscoveredCustomizers(false);
        assertFalse("After disabling it should be false", builder.isAddDiscoveredCustomizers());

        // Re‑enable and verify again
        builder.addDiscoveredCustomizers(true);
        assertTrue("After re‑enabling it should be true", builder.isAddDiscoveredCustomizers());
    }
}
