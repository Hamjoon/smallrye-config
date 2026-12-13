package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_58_SBTest {

    @Test
    public void testIsAddDiscoveredValidator() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Capture the default value of the flag.
        boolean defaultValue = builder.isAddDiscoveredValidator();

        // Access the private field via reflection.
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        field.setAccessible(true);

        // Flip the flag to the opposite of the default and verify the getter reflects the change.
        boolean opposite = !defaultValue;
        field.setBoolean(builder, opposite);
        assertEquals("isAddDiscoveredValidator() should reflect the flipped value",
                opposite, builder.isAddDiscoveredValidator());

        // Restore the original default value and verify the getter matches it.
        field.setBoolean(builder, defaultValue);
        assertEquals("Getter should match the originally observed default value after restoration",
                defaultValue, builder.isAddDiscoveredValidator());
    }
}
