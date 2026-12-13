package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_58_SBTest {

    @Test
    public void testIsAddDiscoveredValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value (the library defines it as true)
        assertTrue("Default addDiscoveredValidator should be true", builder.isAddDiscoveredValidator());

        // The builder only provides a no‑arg addDiscoveredValidator() method.
        // Invoking it should not change the flag.
        builder.addDiscoveredValidator();
        assertTrue("After invoking addDiscoveredValidator(), flag should remain true",
                builder.isAddDiscoveredValidator());
    }
}
