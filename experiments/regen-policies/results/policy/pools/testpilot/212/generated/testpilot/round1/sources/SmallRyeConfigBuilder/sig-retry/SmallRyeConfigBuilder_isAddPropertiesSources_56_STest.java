package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddPropertiesSources_56_STest {

    @Test
    public void testIsAddPropertiesSources() {
        // Create a new builder.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Explicitly enable adding properties sources – this is the operation whose flag we want to verify.
        builder.addPropertiesSources();

        // Verify that the flag is now enabled.
        assertTrue("addPropertiesSources should be enabled after calling addPropertiesSources()", 
                   builder.isAddPropertiesSources());
    }
}
