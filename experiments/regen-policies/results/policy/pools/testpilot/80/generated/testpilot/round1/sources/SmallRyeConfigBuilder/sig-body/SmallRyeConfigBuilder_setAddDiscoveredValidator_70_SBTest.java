package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredValidator(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredValidator_70_SBTest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value (the implementation defaults to true, but we only need to
        // ensure that the setter actually changes the internal state)
        // Set the flag to false and capture the returned builder
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);

        // The method must be fluent – it should return the same builder instance
        assertSame("setAddDiscoveredValidator should return the same builder instance", builder, returned);

        // Use reflection to read the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);

        // The flag should now be false
        assertFalse("addDiscoveredValidator flag should be false after setter call", flagValue);

        // Set the flag back to true and verify again
        builder.setAddDiscoveredValidator(true);
        boolean flagValueAfterReset = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredValidator flag should be true after resetting", flagValueAfterReset);
    }
}
