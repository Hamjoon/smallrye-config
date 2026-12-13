package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredValidator(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredValidator_71_STest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        // Create a new builder – the default for the flag should be true.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value via reflection.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);
        assertTrue("Default addDiscoveredValidator should be true", (Boolean) flagField.get(builder));

        // Call the method with false and verify fluent return.
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);
        assertSame("Method should return the same builder instance", builder, returned);

        // Verify that the internal flag has been updated.
        assertFalse("addDiscoveredValidator should be false after setter", (Boolean) flagField.get(builder));

        // Switch it back to true and verify again.
        builder.setAddDiscoveredValidator(true);
        assertTrue("addDiscoveredValidator should be true after resetting", (Boolean) flagField.get(builder));
    }
}
