package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SBTest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);

        // Verify the default value (the implementation sets it to false before the method is called)
        boolean defaultValue = (boolean) flagField.get(builder);
        assertFalse("addDiscoveredInterceptors should be false by default", defaultValue);

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredInterceptors should return the same builder instance", builder, returned);

        // Verify that the flag has been switched to true
        boolean afterValue = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredInterceptors should be true after invocation", afterValue);
    }
}
