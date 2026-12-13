package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredSources(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredSources_61_SBTest {

    @Test
    public void testSetAddDiscoveredSources() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the method returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(false);
        assertSame("setAddDiscoveredSources should return the same builder instance", builder, returned);

        // Use reflection to read the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);
        assertFalse("addDiscoveredSources flag should be false after calling setAddDiscoveredSources(false)", flagValue);

        // Switch the flag back to true and verify again
        builder.setAddDiscoveredSources(true);
        flagValue = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredSources flag should be true after calling setAddDiscoveredSources(true)", flagValue);
    }
}
