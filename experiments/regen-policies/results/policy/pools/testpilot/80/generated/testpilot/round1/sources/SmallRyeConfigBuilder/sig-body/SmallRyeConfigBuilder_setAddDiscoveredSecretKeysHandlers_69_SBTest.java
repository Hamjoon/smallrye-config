package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredSecretKeysHandlers(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_69_SBTest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify default value (the builder's default is true in the current implementation,
        // but we do not rely on that – we just check that the setter changes the value).
        // First set to true and assert.
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertFieldEquals(builder, true, "addDiscoveredSecretKeysHandlers");

        // Then set to false and assert.
        builder.setAddDiscoveredSecretKeysHandlers(false);
        assertFieldEquals(builder, false, "addDiscoveredSecretKeysHandlers");
    }

    /**
     * Utility that uses reflection to read the private {@code addDiscoveredSecretKeysHandlers}
     * field from {@link SmallRyeConfigBuilder} and compare it with the expected value.
     */
    private static void assertFieldEquals(SmallRyeConfigBuilder builder, boolean expected, String fieldName)
            throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object actual = field.get(builder);
        assertEquals("Field '" + fieldName + "' should be " + expected, expected, actual);
    }
}
