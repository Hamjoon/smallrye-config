package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddPropertiesSources_55_SBTest {

    @Test
    public void testIsAddPropertiesSources() {
        // Create a new builder – by default the flag should be false
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse("addPropertiesSources should be false by default", builder.isAddPropertiesSources());

        // Enable the addition of property sources
        builder.addPropertiesSources();
        assertTrue("addPropertiesSources should be true after calling addPropertiesSources()", builder.isAddPropertiesSources());
    }
}
