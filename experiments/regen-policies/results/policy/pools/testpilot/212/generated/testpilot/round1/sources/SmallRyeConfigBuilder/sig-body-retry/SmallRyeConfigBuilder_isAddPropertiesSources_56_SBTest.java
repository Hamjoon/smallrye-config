package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddPropertiesSources_56_SBTest {

    @Test
    public void testIsAddPropertiesSources() {
        // By default the builder should add properties sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("addPropertiesSources should be true by default", builder.isAddPropertiesSources());

        // The builder only provides a no‑arg addPropertiesSources() method which
        // enables the feature (it is already enabled by default). Calling it
        // should leave the flag true.
        builder.addPropertiesSources();
        assertTrue("addPropertiesSources should remain true after calling the no‑arg method",
                builder.isAddPropertiesSources());

        // No API is currently provided to disable this flag, so the test only
        // verifies the default behaviour and the effect of the available method.
    }
}
