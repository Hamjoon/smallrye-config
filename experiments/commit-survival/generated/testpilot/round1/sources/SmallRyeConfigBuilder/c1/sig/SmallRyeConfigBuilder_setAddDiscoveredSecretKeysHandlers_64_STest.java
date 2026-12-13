package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_64_STest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the fluent API – the method should return the same builder instance
        assertSame("setAddDiscoveredSecretKeysHandlers should return the same builder",
                builder, builder.setAddDiscoveredSecretKeysHandlers(false));

        // Use reflection to inspect the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);

        // After setting to false the internal flag must be false
        assertFalse("The internal flag must be false after calling setAddDiscoveredSecretKeysHandlers(false)",
                (Boolean) flagField.get(builder));

        // Now set the flag to true and verify the change
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue("The internal flag must be true after calling setAddDiscoveredSecretKeysHandlers(true)",
                (Boolean) flagField.get(builder));
    }
}
