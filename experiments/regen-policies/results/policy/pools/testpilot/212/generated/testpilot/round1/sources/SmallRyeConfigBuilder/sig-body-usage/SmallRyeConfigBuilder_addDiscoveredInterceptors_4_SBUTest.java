package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredInterceptors()}.
 * The test verifies that the method toggles the internal flag
 * {@code addDiscoveredInterceptors} and returns the same builder instance,
 * which is the contract defined by the API.
 */
public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SBUTest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a fresh builder – the flag should be false by default.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Use reflection to read the private boolean field.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        assertFalse("Flag should be false before calling addDiscoveredInterceptors()", 
                    (Boolean) flagField.get(builder));

        // Call the method under test and verify fluent return.
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        assertSame("Method should return the same builder instance", builder, returned);

        // The flag must now be true.
        assertTrue("Flag should be true after calling addDiscoveredInterceptors()", 
                   (Boolean) flagField.get(builder));
    }
}
