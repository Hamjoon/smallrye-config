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
        // 1. Verify the default value (the builder should add discovered interceptors by default)
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        boolean defaultValue = (boolean) flagField.get(defaultBuilder);
        assertTrue("Discovered interceptors should be added by default", defaultValue);

        // 2. Disable the discovery and verify the flag is updated
        SmallRyeConfigBuilder disabledBuilder = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(false);
        boolean disabledValue = (boolean) flagField.get(disabledBuilder);
        assertFalse("Discovered interceptors should be disabled after calling setAddDiscoveredInterceptors(false)",
                disabledValue);

        // 3. Re‑enable the discovery and verify the flag flips back
        SmallRyeConfigBuilder reenabledBuilder = new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(true);
        boolean reenabledValue = (boolean) flagField.get(reenabledBuilder);
        assertTrue("Discovered interceptors should be re‑enabled after calling setAddDiscoveredInterceptors(true)",
                reenabledValue);
    }
}
