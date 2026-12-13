package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_build_72_SBUTest {

    @Test
    public void testBuild() {
        // Set a system property that will be picked up by the default config sources
        System.setProperty("test.prop", "42");
        try {
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()   // loads system properties, env vars, etc.
                    .build();

            // Verify that a SmallRyeConfig instance is returned
            assertNotNull("Config should not be null", config);
            assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

            // Verify that the property we set is visible through the config
            int value = config.getValue("test.prop", int.class);
            assertEquals("The value of test.prop should be 42", 42, value);
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty("test.prop");
        }
    }
}
