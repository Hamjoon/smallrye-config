package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_62_STest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        // Create a builder and disable discovered converters
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.setAddDiscoveredConverters(false);

        // Verify the internal flag was set to false
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);
        assertFalse("addDiscoveredConverters should be false after disabling", flagValue);

        // Enable discovered converters again
        builder.setAddDiscoveredConverters(true);
        flagValue = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredConverters should be true after enabling", flagValue);
    }
}
