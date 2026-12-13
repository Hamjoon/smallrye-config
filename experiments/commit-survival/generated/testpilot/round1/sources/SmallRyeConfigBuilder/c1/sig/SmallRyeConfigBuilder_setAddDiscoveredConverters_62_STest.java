package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredConverters_62_STest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        // Create a new builder – by default the flag is true
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // Verify the default value is true
        assertTrue("Default addDiscoveredConverters should be true", (Boolean) flagField.get(builder));

        // Set the flag to false and verify the builder is returned (fluent API)
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(false);
        assertSame("setAddDiscoveredConverters should return the same builder instance", builder, returned);
        assertFalse("addDiscoveredConverters should be false after setting to false", (Boolean) flagField.get(builder));

        // Set the flag back to true and verify the change
        builder.setAddDiscoveredConverters(true);
        assertTrue("addDiscoveredConverters should be true after setting to true", (Boolean) flagField.get(builder));
    }
}
