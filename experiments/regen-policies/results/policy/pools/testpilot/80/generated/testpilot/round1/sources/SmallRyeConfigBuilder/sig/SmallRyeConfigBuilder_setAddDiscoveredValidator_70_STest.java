package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredValidator_70_STest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        // Default builder should have the flag set to true
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);
        assertTrue("Default addDiscoveredValidator should be true", (Boolean) flagField.get(defaultBuilder));

        // Explicitly disable discovered validators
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
