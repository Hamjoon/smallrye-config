package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_addPropertiesSources_13_SBTest {

    @Test
    public void testAddPropertiesSources() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private boolean field that tracks the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addPropertiesSources");
        flagField.setAccessible(true);

        // Verify the default value is false
        assertFalse("addPropertiesSources flag should be false before calling the method",
                (boolean) flagField.get(builder));

        // Call the method under test and capture the returned builder
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();

        // Verify the method returns the same builder instance (fluent API)
        assertSame("addPropertiesSources should return the same builder instance", builder, returned);

        // Verify the flag has been set to true
        assertTrue("addPropertiesSources flag should be true after calling the method",
                (boolean) flagField.get(builder));
    }
}
