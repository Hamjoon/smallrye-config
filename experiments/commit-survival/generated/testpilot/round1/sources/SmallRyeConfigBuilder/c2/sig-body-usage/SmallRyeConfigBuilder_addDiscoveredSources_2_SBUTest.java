package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SBUTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the internal flag is false before the method call
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);
        assertFalse("addDiscoveredSources flag should be false initially", (boolean) flagField.get(builder));

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // Verify the internal flag is now true
        assertTrue("addDiscoveredSources flag should be true after invocation", (boolean) flagField.get(builder));
    }
}
