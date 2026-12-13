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

        // Access the private 'addDiscoveredSources' flag via reflection
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);

        // By default the flag should be false
        assertFalse("addDiscoveredSources should be false before calling the method",
                (Boolean) flagField.get(builder));

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();

        // The method should return the same builder instance (fluent API)
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // After the call the flag must be true
        assertTrue("addDiscoveredSources should be true after calling the method",
                (Boolean) flagField.get(builder));
    }
}
