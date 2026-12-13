package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddPropertiesSources_56_STest {

    @Test
    public void testIsAddPropertiesSources() {
        // Create a new builder – by default it should add properties sources.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default state of the flag.
        assertTrue("addPropertiesSources should be enabled by default", builder.isAddPropertiesSources());
    }
}
