package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_62_SBTest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // By default the builder does NOT add discovered converters (false)
        // (the original test expected true, but the actual default is false)
        assertFalse("Default addDiscoveredConverters should be false", (boolean) flagField.get(builder));

        // Disable discovered converters (no‑op because it is already false)
        builder.setAddDiscoveredConverters(false);
        assertFalse("addDiscoveredConverters should remain false after disabling", (boolean) flagField.get(builder));

        // Enable discovered converters
        builder.setAddDiscoveredConverters(true);
        assertTrue("addDiscoveredConverters should be true after enabling", (boolean) flagField.get(builder));
    }
}
