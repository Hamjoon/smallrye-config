package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_SBTest {

    @Test
    public void testAddDiscoveredSecretKeysHandlers() throws Exception {
        // Arrange: create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("Method should return the same builder instance", builder, returned);

        // Assert 2: the internal flag addDiscoveredSecretKeysHandlers is set to true
        // The field is private, so we access it via reflection.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredSecretKeysHandlers flag should be true after invocation", flagValue);
    }
}
