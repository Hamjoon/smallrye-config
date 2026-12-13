package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_58_STest {

    @Test
    public void testIsAddDiscoveredValidator() {
        // By default the builder should add discovered validators
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredValidator());

        // The builder only provides a no‑arg method to enable discovered validators.
        // Invoking it should keep the flag true (it is already true by default).
        builder.addDiscoveredValidator();
        assertTrue("After calling addDiscoveredValidator(), should still be true",
                builder.isAddDiscoveredValidator());

        // There is no API to explicitly disable discovered validators in this version,
        // so we simply verify that the flag remains true after re‑enabling.
        builder.addDiscoveredValidator();
        assertTrue("After re‑enabling, should still be true", builder.isAddDiscoveredValidator());
    }
}
