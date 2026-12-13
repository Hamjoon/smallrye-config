package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_54_SBTest {

    @Test
    public void testIsAddDiscoveredSources() {
        // By default the discovered‑sources flag should be true
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("addDiscoveredSources should be true by default", builder.isAddDiscoveredSources());

        // The builder only provides a no‑argument method to enable discovered sources.
        // Invoking it should keep the flag true.
        builder.addDiscoveredSources();
        assertTrue("addDiscoveredSources should remain true after invoking the no‑arg method",
                builder.isAddDiscoveredSources());
    }
}
