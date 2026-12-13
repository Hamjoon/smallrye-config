package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_11_SUTest {

    @Test
    public void testAddDefaultSources() {
        // Build a configuration that only contains the default sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        // The default sources must include the system properties source.
        // Verify that a well‑known system property can be read through the config.
        String expectedJavaVersion = System.getProperty("java.version");
        assertNotNull("System property 'java.version' should be present", expectedJavaVersion);

        String actualJavaVersion = config.getValue("java.version", String.class);
        assertEquals("The value obtained from SmallRyeConfig must match the system property",
                expectedJavaVersion, actualJavaVersion);
    }
}
