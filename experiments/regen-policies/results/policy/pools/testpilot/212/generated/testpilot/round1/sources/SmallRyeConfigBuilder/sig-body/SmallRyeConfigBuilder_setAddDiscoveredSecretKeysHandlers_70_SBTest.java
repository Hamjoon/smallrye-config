package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredSecretKeysHandlers(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_70_SBTest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify fluent API – the method should return the same builder instance
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(true);
        assertSame("setAddDiscoveredSecretKeysHandlers should return the same builder instance", builder, returned);

        // Use reflection to read the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);
        assertTrue("The flag should be true after calling setAddDiscoveredSecretKeysHandlers(true)", flagValue);

        // Now set the flag to false and verify the change
        builder.setAddDiscoveredSecretKeysHandlers(false);
        flagValue = (boolean) flagField.get(builder);
        assertFalse("The flag should be false after calling setAddDiscoveredSecretKeysHandlers(false)", flagValue);
    }
}
