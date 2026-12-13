package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredInterceptors()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SBUTest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a fresh builder – by default the flag should be false
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the internal flag is initially false using reflection
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        assertFalse("Discovered interceptors flag should be false before calling the method",
                (boolean) flagField.get(builder));

        // Call the method under test and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        assertSame("Method should return the same builder instance", builder, returned);

        // After the call the flag must be true
        assertTrue("Discovered interceptors flag should be true after calling the method",
                (boolean) flagField.get(builder));
    }
}
