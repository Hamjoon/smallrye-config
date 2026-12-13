package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredValidator()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredValidator_6_SBTest {

    @Test
    public void testAddDiscoveredValidator() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the internal flag is initially false
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);
        assertFalse("addDiscoveredValidator should be false before calling the method",
                (boolean) flagField.get(builder));

        // Call the method and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();
        assertSame("addDiscoveredValidator should return the same builder instance", builder, returned);

        // Verify the internal flag is now true
        assertTrue("addDiscoveredValidator should be true after calling the method",
                (boolean) flagField.get(builder));

        // Calling the method again must keep the flag true and still return the same instance
        SmallRyeConfigBuilder secondReturn = builder.addDiscoveredValidator();
        assertSame("subsequent calls should still return the same builder instance", builder, secondReturn);
        assertTrue("addDiscoveredValidator should remain true after subsequent calls",
                (boolean) flagField.get(builder));
    }
}
