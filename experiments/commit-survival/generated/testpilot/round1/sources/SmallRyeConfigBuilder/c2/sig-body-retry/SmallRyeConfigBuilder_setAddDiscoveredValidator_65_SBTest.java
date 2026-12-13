package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredValidator(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredValidator_65_SBTest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The actual default value of addDiscoveredValidator in SmallRyeConfigBuilder is false.
        // Verify the default state via reflection.
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);
        assertFalse("Default addDiscoveredValidator should be false", (boolean) flagField.get(builder));

        // Set to true and verify
        builder.setAddDiscoveredValidator(true);
        assertTrue("addDiscoveredValidator should be true after setting to true",
                (boolean) flagField.get(builder));

        // Set back to false and verify
        builder.setAddDiscoveredValidator(false);
        assertFalse("addDiscoveredValidator should be false after setting to false",
                (boolean) flagField.get(builder));
    }
}
