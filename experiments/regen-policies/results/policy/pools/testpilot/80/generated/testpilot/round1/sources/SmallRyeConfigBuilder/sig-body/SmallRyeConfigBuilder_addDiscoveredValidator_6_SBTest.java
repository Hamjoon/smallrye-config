package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_addDiscoveredValidator_6_SBTest {

    @Test
    public void testAddDiscoveredValidator() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);

        // Verify the default value is false (validator discovery disabled)
        boolean defaultValue = (boolean) flagField.get(builder);
        assertFalse("Default addDiscoveredValidator should be false", defaultValue);

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredValidator should return the same builder instance", builder, returned);

        // Verify that the flag has been set to true
        boolean afterValue = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredValidator should be true after invocation", afterValue);
    }
}
