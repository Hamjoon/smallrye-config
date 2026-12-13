package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_69_STest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);

        // Verify fluent API (method returns the same builder instance)
        assertSame(builder, builder.setAddDiscoveredSecretKeysHandlers(false));
        // Verify the flag is set to false
        assertFalse((Boolean) flagField.get(builder));

        // Set it back to true and verify
        assertSame(builder, builder.setAddDiscoveredSecretKeysHandlers(true));
        assertTrue((Boolean) flagField.get(builder));
    }
}
