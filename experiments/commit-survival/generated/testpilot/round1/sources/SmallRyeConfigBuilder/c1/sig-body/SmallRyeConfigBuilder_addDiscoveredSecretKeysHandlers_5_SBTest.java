package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_SBTest {

    @Test
    public void testAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();

        // Verify that the method returns the same builder (fluent API)
        assertSame("addDiscoveredSecretKeysHandlers should return the same builder instance", builder, returned);

        // Use reflection to inspect the private flag that the method sets
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);
        Object flagValue = flagField.get(builder);

        // The flag should be a Boolean and be true after the call
        assertTrue("The internal addDiscoveredSecretKeysHandlers flag must be true after invocation",
                flagValue instanceof Boolean && (Boolean) flagValue);
    }
}
