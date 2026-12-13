package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_62_SBTest {

    @Test
    public void testIsAddDiscoveredValidator() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the flag should be true (as defined in the implementation)
        assertTrue("Default addDiscoveredValidator should be true", builder.isAddDiscoveredValidator());

        // Use reflection to flip the private field and verify the getter reflects the change
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);

        // Set the flag to false and verify
        flagField.setBoolean(builder, false);
        assertFalse("After setting to false, addDiscoveredValidator should be false", builder.isAddDiscoveredValidator());

        // Set the flag back to true and verify again
        flagField.setBoolean(builder, true);
        assertTrue("After setting back to true, addDiscoveredValidator should be true", builder.isAddDiscoveredValidator());
    }
}
