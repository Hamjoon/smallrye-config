package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredValidator_65_STest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The method should be fluent – it must return the same builder instance
        assertSame("Fluent API contract broken", builder, builder.setAddDiscoveredValidator(false));

        // Use reflection to verify that the internal flag is actually changed
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);

        // After setting to false the flag must be false
        assertFalse("Flag should be false after setAddDiscoveredValidator(false)",
                (Boolean) flagField.get(builder));

        // Set the flag to true and verify again
        builder.setAddDiscoveredValidator(true);
        assertTrue("Flag should be true after setAddDiscoveredValidator(true)",
                (Boolean) flagField.get(builder));
    }
}
