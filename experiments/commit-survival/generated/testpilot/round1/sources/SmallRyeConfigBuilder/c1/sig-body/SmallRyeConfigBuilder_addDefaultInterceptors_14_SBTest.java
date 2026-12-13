package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_addDefaultInterceptors_14_SBTest {

    @Test
    public void testAddDefaultInterceptors() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();

        // The method should return the same builder instance (fluent API)
        assertSame("addDefaultInterceptors should return the same builder instance", builder, returned);

        // Use reflection to verify that the internal flag was set to true
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDefaultInterceptors");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);

        assertTrue("The addDefaultInterceptors flag should be true after invocation", flagValue);
    }
}
