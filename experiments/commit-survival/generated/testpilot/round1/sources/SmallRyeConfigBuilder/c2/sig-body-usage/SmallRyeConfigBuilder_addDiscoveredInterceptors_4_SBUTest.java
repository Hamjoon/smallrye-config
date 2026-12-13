package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SBUTest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a fresh builder – the flag should be false by default
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);

        // Verify the initial state
        assertFalse("addDiscoveredInterceptors should be false before the method call",
                (Boolean) flagField.get(builder));

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();

        // The method must be fluent – it should return the same builder instance
        assertSame("addDiscoveredInterceptors must return the same builder instance", builder, returned);

        // Verify that the internal flag has been switched on
        assertTrue("addDiscoveredInterceptors should be true after the method call",
                (Boolean) flagField.get(builder));
    }
}
