package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SBUTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);

        // The flag should be false by default
        assertFalse("addDiscoveredSources should be false before the method call",
                (boolean) flagField.get(builder));

        // Call the method under test and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // After the call the flag must be true
        assertTrue("addDiscoveredSources should set the flag to true",
                (boolean) flagField.get(builder));
    }
}
