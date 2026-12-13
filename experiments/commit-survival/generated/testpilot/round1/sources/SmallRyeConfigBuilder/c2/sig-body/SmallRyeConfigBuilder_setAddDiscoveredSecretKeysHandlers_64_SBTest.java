package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_64_SBTest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The method should be fluent – it must return the same builder instance.
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSecretKeysHandlers(true);
        assertSame("setAddDiscoveredSecretKeysHandlers should return the same builder instance", builder, returned);

        // Verify that the internal flag was set to true.
        assertTrue("addDiscoveredSecretKeysHandlers flag should be true after setting true",
                (boolean) getAddDiscoveredSecretKeysHandlersField(builder));

        // Change the flag to false and verify again.
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFalse("addDiscoveredSecretKeysHandlers flag should be false after setting false",
                (boolean) getAddDiscoveredSecretKeysHandlersField(builder));
    }

    /**
     * Uses reflection to read the private {@code addDiscoveredSecretKeysHandlers}
     * field from {@link SmallRyeConfigBuilder}.
     */
    private static Object getAddDiscoveredSecretKeysHandlersField(SmallRyeConfigBuilder builder) throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        field.setAccessible(true);
        return field.get(builder);
    }
}
