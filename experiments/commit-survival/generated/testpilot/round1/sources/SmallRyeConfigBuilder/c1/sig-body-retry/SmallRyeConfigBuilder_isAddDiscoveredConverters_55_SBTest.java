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

        // Explicitly enable discovered converters (no‑arg method)
        SmallRyeConfigBuilder enabledBuilder = new SmallRyeConfigBuilder()
                .addDiscoveredConverters();
        assertTrue("Builder after calling addDiscoveredConverters() should return true",
                enabledBuilder.isAddDiscoveredConverters());
    }
}
