package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.Converters;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.PropertiesConfigSourceLoader;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredValidator(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredValidator_71_SBTest {

    @Test
    public void testSetAddDiscoveredValidator() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify fluent API – the method should return the same builder instance
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(false);
        assertSame("setAddDiscoveredValidator should return the same builder instance", builder, returned);

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredValidator");
        flagField.setAccessible(true);

        // After setting to false, the internal flag must be false
        boolean flagValue = (boolean) flagField.get(builder);
        assertFalse("addDiscoveredValidator flag should be false after setAddDiscoveredValidator(false)", flagValue);

        // Now set the flag to true and verify the change
        builder.setAddDiscoveredValidator(true);
        flagValue = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredValidator flag should be true after setAddDiscoveredValidator(true)", flagValue);
    }
}
