package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SBTest {

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        flagField.setAccessible(true);

        // By default the flag should be false (the builder has not been asked to add discovered customizers)
        assertFalse("Default addDiscoveredCustomizers flag should be false", flagField.getBoolean(builder));

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // After the call the internal flag must be true
        assertTrue("addDiscoveredCustomizers flag should be true after invocation", flagField.getBoolean(builder));

        // Calling the method again must keep the flag true and still return the same instance
        SmallRyeConfigBuilder secondReturn = builder.addDiscoveredCustomizers();
        assertSame("Second call should still return the same builder instance", builder, secondReturn);
        assertTrue("Flag must remain true after a second call", flagField.getBoolean(builder));
    }
}
