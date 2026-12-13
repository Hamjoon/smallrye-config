package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSources_2_SBTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify that the method returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // Use reflection to inspect the private flag that the method sets
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);

        // The flag must be true after the call
        assertTrue("The addDiscoveredSources flag should be true after invoking addDiscoveredSources()", flagValue);
    }
}
