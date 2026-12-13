package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SBTest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();

        // Verify fluent API contract – the same instance is returned
        assertSame("addDiscoveredInterceptors() should return the same builder instance", builder, returned);

        // Use reflection to inspect the private flag that the method sets
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);

        // The flag must be true after the call
        assertTrue("The addDiscoveredInterceptors flag should be true after invoking addDiscoveredInterceptors()", flagValue);
    }
}
