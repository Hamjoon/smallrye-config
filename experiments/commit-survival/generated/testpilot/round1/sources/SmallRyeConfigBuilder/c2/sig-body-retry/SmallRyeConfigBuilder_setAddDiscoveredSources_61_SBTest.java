package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_61_SBTest {

    @Test
    public void testSetAddDiscoveredSources() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value of the flag.
        // In the current SmallRyeConfigBuilder implementation the default is **false**.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);
        assertFalse("Default addDiscoveredSources should be false", (boolean) flagField.get(builder));

        // Call the method with false and verify fluent return
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(false);
        assertSame("Method should return the same builder instance", builder, returned);

        // Verify that the internal flag has been updated to false
        assertFalse("addDiscoveredSources should be false after setter call", (boolean) flagField.get(builder));

        // Call the method again with true and verify the change
        builder.setAddDiscoveredSources(true);
        assertTrue("addDiscoveredSources should be true after setter call", (boolean) flagField.get(builder));
    }
}
