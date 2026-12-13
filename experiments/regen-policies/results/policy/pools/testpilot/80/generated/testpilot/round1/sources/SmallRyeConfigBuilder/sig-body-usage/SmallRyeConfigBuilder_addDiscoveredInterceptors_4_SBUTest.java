package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SBUTest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test and verify the fluent API contract
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        assertSame("addDiscoveredInterceptors() should return the same builder instance", builder, returned);

        // Use reflection to verify that the internal flag was set to true
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        Object flagValue = flagField.get(builder);

        // The flag is a primitive boolean, so it will be autoboxed to Boolean
        assertTrue("The internal addDiscoveredInterceptors flag must be true after calling addDiscoveredInterceptors()", 
                   Boolean.TRUE.equals(flagValue));
    }
}
