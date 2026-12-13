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

        // The internal flag should be false before the method is invoked
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        assertFalse("addDiscoveredInterceptors flag should be false by default", (boolean) flagField.get(builder));

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();

        // The method must return the same builder instance (fluent API)
        assertSame("addDiscoveredInterceptors should return the same builder instance", builder, returned);

        // After invocation the internal flag must be true
        assertTrue("addDiscoveredInterceptors flag should be true after calling the method",
                (boolean) flagField.get(builder));
    }
}
