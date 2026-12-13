package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddPropertiesSources_65_SBTest {

    @Test
    public void testSetAddPropertiesSources() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the fluent API returns the same builder instance
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(false);
        assertSame("setAddPropertiesSources should return the same builder instance", builder, returned);

        // Use reflection to inspect the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addPropertiesSources");
        flagField.setAccessible(true);

        // After setting to false the internal flag must be false
        boolean flagValue = (Boolean) flagField.get(builder);
        assertFalse("addPropertiesSources flag should be false after calling setAddPropertiesSources(false)", flagValue);

        // Set the flag back to true and verify the change
        builder.setAddPropertiesSources(true);
        flagValue = (Boolean) flagField.get(builder);
        assertTrue("addPropertiesSources flag should be true after calling setAddPropertiesSources(true)", flagValue);
    }
}
