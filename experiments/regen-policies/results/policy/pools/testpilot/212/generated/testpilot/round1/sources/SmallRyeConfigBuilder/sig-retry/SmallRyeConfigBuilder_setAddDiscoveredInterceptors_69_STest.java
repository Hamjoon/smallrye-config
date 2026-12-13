package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredInterceptors(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_69_STest {

    @Test
    public void testSetAddDiscoveredInterceptors() throws Exception {
        // 1. Verify the default value (the builder does NOT add discovered interceptors by default)
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        boolean defaultValue = (boolean) flagField.get(defaultBuilder);
        assertFalse("Discovered interceptors should NOT be added by default", defaultValue);

        // 2. Enable the discovery and verify the flag is updated
        SmallRyeConfigBuilder enabledBuilder = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(true);
        boolean enabledValue = (boolean) flagField.get(enabledBuilder);
        assertTrue("Discovered interceptors should be enabled after calling setAddDiscoveredInterceptors(true)",
                enabledValue);

        // 3. Disable the discovery again and verify the flag flips back
        SmallRyeConfigBuilder disabledBuilder = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(false);
        boolean disabledValue = (boolean) flagField.get(disabledBuilder);
        assertFalse("Discovered interceptors should be disabled after calling setAddDiscoveredInterceptors(false)",
                disabledValue);
    }
}
