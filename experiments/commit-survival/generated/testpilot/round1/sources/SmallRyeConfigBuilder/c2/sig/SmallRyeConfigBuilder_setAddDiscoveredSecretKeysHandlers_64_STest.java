package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredSecretKeysHandlers(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_64_STest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // --------------------------------------------------------------------
        // 1. Verify fluent API – the method must return the same builder instance
        // --------------------------------------------------------------------
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(false);
        assertSame("setAddDiscoveredSecretKeysHandlers should return the same builder instance",
                builder, returned);

        // --------------------------------------------------------------------
        // 2. Verify that the internal flag is correctly updated to false
        // --------------------------------------------------------------------
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);
        assertFalse("The flag should be false after calling setAddDiscoveredSecretKeysHandlers(false)",
                flagValue);

        // --------------------------------------------------------------------
        // 3. Verify that setting the flag to true works as expected
        // --------------------------------------------------------------------
        builder.setAddDiscoveredSecretKeysHandlers(true);
        boolean flagValueTrue = (boolean) flagField.get(builder);
        assertTrue("The flag should be true after calling setAddDiscoveredSecretKeysHandlers(true)",
                flagValueTrue);
    }
}
