package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultSources_54_SBTest {

    @Test
    public void testIsAddDefaultSources() throws Exception {
        // By default the builder should add the default sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default addDefaultSources should be true", builder.isAddDefaultSources());

        // The public API no longer provides a method to disable the default sources directly.
        // Use reflection to flip the internal flag and verify the behaviour of isAddDefaultSources().
        Field flag = SmallRyeConfigBuilder.class.getDeclaredField("addDefaultSources");
        flag.setAccessible(true);
        flag.setBoolean(builder, false);
        assertFalse("After disabling via reflection, addDefaultSources should be false", builder.isAddDefaultSources());

        // Re‑enable using the public method (which sets the flag back to true)
        builder.addDefaultSources();
        assertTrue("After re‑enabling, addDefaultSources should be true", builder.isAddDefaultSources());
    }
}
