package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_STest {

    @Test
    public void testAddDiscoveredSecretKeysHandlers() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder result = builder.addDiscoveredSecretKeysHandlers();

        // Verify that the method returns the same builder instance (fluent API contract)
        assertSame("addDiscoveredSecretKeysHandlers should return the same builder instance", builder, result);

        // The method is expected not to throw and to leave the builder in a usable state.
        // Build a config to ensure the builder is still functional after the call.
        // No specific secret‑key handlers are required for this basic contract test.
        try {
            builder.build();
        } catch (Exception e) {
            fail("Builder should be able to build a config after addDiscoveredSecretKeysHandlers: " + e);
        }
    }
}
