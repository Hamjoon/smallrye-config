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
 * Tests the {@link SmallRyeConfigBuilder#addDiscoveredConverters()} method.
 * The method is expected to set the internal {@code addDiscoveredConverters}
 * flag to {@code true} and return the builder itself for fluent usage.
 */
public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SBUTest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private flag that records whether discovered converters should be added
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        flagField.setAccessible(true);

        // Verify the default value is false
        boolean defaultValue = (boolean) flagField.get(builder);
        assertFalse("addDiscoveredConverters should be false by default", defaultValue);

        // Call the method under test and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        assertSame("addDiscoveredConverters should return the same builder instance", builder, returned);

        // Verify the flag has been switched to true
        boolean afterCall = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredConverters should set the flag to true", afterCall);
    }
}
