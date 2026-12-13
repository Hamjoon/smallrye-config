package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SBUTest {

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that the method toggles
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        flagField.setAccessible(true);

        // The flag should be false before the method call (the default state)
        boolean before = flagField.getBoolean(builder);
        // We don't make a strict assertion about the default because it may change,
        // but we record it for debugging purposes.
        System.out.println("addDiscoveredCustomizers flag before call: " + before);

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // Verify that the method returns the same builder instance (fluent API)
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // Verify that the internal flag has been set to true
        boolean after = flagField.getBoolean(builder);
        assertTrue("addDiscoveredCustomizers flag must be true after invocation", after);
    }
}
