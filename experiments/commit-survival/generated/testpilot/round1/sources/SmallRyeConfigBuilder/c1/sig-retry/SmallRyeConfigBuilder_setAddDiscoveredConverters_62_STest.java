package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_62_STest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        // Create a new builder – the default value of the flag depends on the library version.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // Verify the default value (in the current version it is false)
        assertFalse("Default addDiscoveredConverters should be false", (Boolean) flagField.get(builder));

        // Set the flag to true and verify the builder is returned (fluent API)
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(true);
        assertSame("setAddDiscoveredConverters should return the same builder instance", builder, returned);
        assertTrue("addDiscoveredConverters should be true after setting to true", (Boolean) flagField.get(builder));

        // Set the flag back to false and verify the change
        builder.setAddDiscoveredConverters(false);
        assertFalse("addDiscoveredConverters should be false after setting to false", (Boolean) flagField.get(builder));
    }
}
