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
        // Create a new builder.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the internal flag via reflection.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);

        // Capture the default value (do not assert a specific value – it may change across versions).
        Boolean defaultValue = (Boolean) flagField.get(builder);
        assertNotNull("Default addDiscoveredValidator should not be null", defaultValue);

        // Call the method with false and verify fluent return.
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);
        assertSame("Method should return the same builder instance", builder, returned);

        // Verify that the internal flag has been updated to false.
        assertFalse("addDiscoveredValidator should be false after setter", (Boolean) flagField.get(builder));

        // Switch it back to true and verify again.
        builder.setAddDiscoveredValidator(true);
        assertTrue("addDiscoveredValidator should be true after resetting", (Boolean) flagField.get(builder));

        // Finally, ensure that resetting to the original default restores the same value.
        builder.setAddDiscoveredValidator(defaultValue);
        assertEquals("addDiscoveredValidator should be restored to its original default",
                defaultValue, (Boolean) flagField.get(builder));
    }
}
