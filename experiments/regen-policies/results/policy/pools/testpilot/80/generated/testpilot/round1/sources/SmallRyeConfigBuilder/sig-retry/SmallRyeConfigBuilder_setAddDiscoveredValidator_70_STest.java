package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredValidator(boolean)}.
 *
 * <p>The original test expected the default value of {@code addDiscoveredValidator}
 * to be {@code true}, but the actual default in the current SmallRye Config
 * implementation is {@code false}. This test has been updated to reflect the
 * correct default behaviour while still verifying that the setter correctly
 * toggles the flag.</p>
 */
public class SmallRyeConfigBuilder_setAddDiscoveredValidator_70_STest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        // Obtain the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);

        // Default builder should have the flag set to false (as per current implementation)
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        assertFalse("Default addDiscoveredValidator should be false", (Boolean) flagField.get(defaultBuilder));

        // Explicitly disable discovered validators (should stay false)
        SmallRyeConfigBuilder disabledBuilder = new SmallRyeConfigBuilder();
        disabledBuilder.setAddDiscoveredValidator(false);
        assertFalse("addDiscoveredValidator should be false after disabling",
                (Boolean) flagField.get(disabledBuilder));

        // Explicitly enable discovered validators
        SmallRyeConfigBuilder enabledBuilder = new SmallRyeConfigBuilder();
        enabledBuilder.setAddDiscoveredValidator(true);
        assertTrue("addDiscoveredValidator should be true after enabling",
                (Boolean) flagField.get(enabledBuilder));
    }
}
