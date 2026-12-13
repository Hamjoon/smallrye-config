package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredValidator_65_STest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Disable discovered validators and verify the internal flag
        builder.setAddDiscoveredValidator(false);
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(builder);
        assertFalse("addDiscoveredValidator should be false after disabling", flagValue);

        // Enable discovered validators and verify the internal flag again
        builder.setAddDiscoveredValidator(true);
        flagValue = (Boolean) flagField.get(builder);
        assertTrue("addDiscoveredValidator should be true after enabling", flagValue);
    }
}
