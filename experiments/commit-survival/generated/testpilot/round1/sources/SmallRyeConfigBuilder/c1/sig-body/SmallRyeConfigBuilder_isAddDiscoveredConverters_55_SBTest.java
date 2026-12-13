package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_55_SBTest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // By default the builder should add discovered converters
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        assertTrue("Default builder should have addDiscoveredConverters = true",
                defaultBuilder.isAddDiscoveredConverters());

        // When the flag is explicitly disabled the getter must reflect that
        SmallRyeConfigBuilder disabledBuilder = new SmallRyeConfigBuilder()
                .addDiscoveredConverters(false);
        assertFalse("Builder with addDiscoveredConverters(false) should return false",
                disabledBuilder.isAddDiscoveredConverters());

        // Re‑enable it and verify the getter again
        SmallRyeConfigBuilder reenabledBuilder = new SmallRyeConfigBuilder()
                .addDiscoveredConverters(false)
                .addDiscoveredConverters(true);
        assertTrue("Builder after re‑enabling should return true",
                reenabledBuilder.isAddDiscoveredConverters());
    }
}
