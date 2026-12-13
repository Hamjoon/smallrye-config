package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddPropertiesSources_55_STest {

    @Test
    public void testIsAddPropertiesSources() {
        // By default the builder should add properties sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should add properties sources", builder.isAddPropertiesSources());

        // Calling the no‑arg method does not change the flag; it simply adds the sources
        builder.addPropertiesSources();
        assertTrue("After invoking addPropertiesSources(), the flag should still be true",
                builder.isAddPropertiesSources());

        // The builder does not provide a public API to disable this behaviour,
        // so the flag remains true throughout the lifecycle of the builder.
    }
}
