package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SBUTest {

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that tracks the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        flagField.setAccessible(true);

        // Verify the default value is false (no customizers discovered yet)
        boolean defaultFlag = (boolean) flagField.get(builder);
        assertFalse("Default addDiscoveredCustomizers flag should be false", defaultFlag);

        // Call the method under test and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // Verify that the flag has been switched to true
        boolean afterFlag = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredCustomizers flag should be true after invocation", afterFlag);
    }
}
