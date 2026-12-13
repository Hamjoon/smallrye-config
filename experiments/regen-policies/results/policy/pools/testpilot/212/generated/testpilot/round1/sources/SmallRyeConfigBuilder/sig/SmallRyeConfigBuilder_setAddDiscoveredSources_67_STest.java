package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_67_STest {

    @Test
    public void testSetAddDiscoveredSources() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value of the internal flag (should be true)
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);
        assertTrue("Default addDiscoveredSources flag should be true", (boolean) flagField.get(builder));

        // Call the method with false and verify fluent return
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(false);
        assertSame("Method should return the same builder instance", builder, returned);

        // Verify that the internal flag was updated to false
        assertFalse("addDiscoveredSources flag should be false after setting to false",
                (boolean) flagField.get(builder));

        // Call the method with true again and verify the flag flips back
        builder.setAddDiscoveredSources(true);
        assertTrue("addDiscoveredSources flag should be true after setting to true",
                (boolean) flagField.get(builder));
    }
}
