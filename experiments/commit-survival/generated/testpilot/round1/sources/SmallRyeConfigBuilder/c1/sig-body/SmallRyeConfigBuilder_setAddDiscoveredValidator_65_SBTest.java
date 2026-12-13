package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredValidator_65_SBTest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        // Create a builder and verify the default value is true
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        field.setAccessible(true);
        assertTrue("Default addDiscoveredValidator should be true", (boolean) field.get(builder));

        // Set the flag to false and verify the internal state changes
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);
        assertSame("Fluent API should return the same builder instance", builder, returned);
        assertFalse("addDiscoveredValidator should be false after setting to false", (boolean) field.get(builder));

        // Set the flag back to true and verify again
        builder.setAddDiscoveredValidator(true);
        assertTrue("addDiscoveredValidator should be true after setting to true", (boolean) field.get(builder));
    }
}
