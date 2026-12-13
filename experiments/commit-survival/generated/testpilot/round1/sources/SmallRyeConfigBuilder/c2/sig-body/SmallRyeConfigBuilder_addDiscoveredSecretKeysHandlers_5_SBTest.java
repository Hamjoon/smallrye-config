package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredSecretKeysHandlers()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_SBTest {

    @Test
    public void testAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private flag that the method toggles
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);

        // Verify the default value (should be false before the method is invoked)
        Object before = flagField.get(builder);
        assertTrue("The flag should be a Boolean", before instanceof Boolean);
        assertFalse("Default value of addDiscoveredSecretKeysHandlers must be false", (Boolean) before);

        // Invoke the method under test and capture the returned builder
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();

        // The method should be fluent – it must return the same instance
        assertSame("addDiscoveredSecretKeysHandlers() must return the same builder instance", builder, returned);

        // Verify that the flag is now true
        Object after = flagField.get(builder);
        assertTrue("After calling addDiscoveredSecretKeysHandlers() the flag must be true", (Boolean) after);
    }
}
