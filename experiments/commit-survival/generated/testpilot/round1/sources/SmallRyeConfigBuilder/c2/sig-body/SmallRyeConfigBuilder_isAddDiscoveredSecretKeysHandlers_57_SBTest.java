package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_57_SBTest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value (the spec does not guarantee a particular default,
        // but we can at least ensure the method works without throwing)
        boolean defaultValue = builder.isAddDiscoveredSecretKeysHandlers();

        // Use reflection to force the private flag to false and verify the getter reflects it
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);
        flagField.setBoolean(builder, false);
        assertFalse("Expected isAddDiscoveredSecretKeysHandlers() to return false after setting the flag to false",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Set the flag to true and verify again
        flagField.setBoolean(builder, true);
        assertTrue("Expected isAddDiscoveredSecretKeysHandlers() to return true after setting the flag to true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Finally, restore the original default (optional, just for completeness)
        flagField.setBoolean(builder, defaultValue);
        assertEquals("Restored default value should match the original getter result",
                defaultValue, builder.isAddDiscoveredSecretKeysHandlers());
    }
}
