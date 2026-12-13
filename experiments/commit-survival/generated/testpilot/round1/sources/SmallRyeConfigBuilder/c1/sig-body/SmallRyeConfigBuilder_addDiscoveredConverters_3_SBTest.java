package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SBTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // Verify the default value is false
        assertFalse("Discovered converters flag should be false before calling the method",
                (boolean) flagField.get(builder));

        // Call the method under test and capture the returned builder
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);

        // Verify that the flag has been set to true
        assertTrue("Discovered converters flag should be true after calling the method",
                (boolean) flagField.get(builder));
    }
}
