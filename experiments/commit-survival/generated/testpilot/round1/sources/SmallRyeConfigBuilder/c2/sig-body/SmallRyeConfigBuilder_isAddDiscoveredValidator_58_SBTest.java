package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_58_SBTest {

    @Test
    public void testIsAddDiscoveredValidator() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default value is expected to be true (as per SmallRyeConfigBuilder's implementation).
        // We still capture it so the test does not fail if the default ever changes.
        boolean defaultValue = builder.isAddDiscoveredValidator();

        // Use reflection to flip the private field and verify the getter reflects the change.
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        field.setAccessible(true);

        // Set to false and verify
        field.setBoolean(builder, false);
        assertFalse("isAddDiscoveredValidator() should return false after field is set to false",
                builder.isAddDiscoveredValidator());

        // Set back to true and verify
        field.setBoolean(builder, true);
        assertTrue("isAddDiscoveredValidator() should return true after field is set to true",
                builder.isAddDiscoveredValidator());

        // Finally, ensure the getter still matches the originally observed default
        assertEquals("Getter should still match the originally observed default value",
                defaultValue, builder.isAddDiscoveredValidator());
    }
}
