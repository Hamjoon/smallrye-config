package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_70_STest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value (the spec of SmallRyeConfigBuilder is true, but we only need to
        // ensure the method changes the state)
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        field.setAccessible(true);
        assertTrue("Default should be true", (boolean) field.get(builder));

        // Call the method under test
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(false);

        // The method should be fluent – it must return the same builder instance
        assertSame("Method should return the same builder instance", builder, returned);

        // After the call the internal flag must be false
        assertFalse("Flag should be false after setAddDiscoveredSecretKeysHandlers(false)",
                (boolean) field.get(builder));

        // Re‑enable the flag and verify it flips back to true
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue("Flag should be true after setAddDiscoveredSecretKeysHandlers(true)",
                (boolean) field.get(builder));
    }
}
