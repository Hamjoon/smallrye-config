package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredInterceptors(boolean)}.
 *
 * The builder keeps the flag in a private field named {@code addDiscoveredInterceptors}.
 * This test uses reflection to verify that the method correctly updates that field.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_63_STest {

    @Test
    public void testSetAddDiscoveredInterceptors() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private field that stores the flag
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);

        // By default the builder should add discovered interceptors (true)
        boolean defaultValue = (boolean) flagField.get(builder);
        assertTrue("Default value of addDiscoveredInterceptors should be true", defaultValue);

        // Disable discovered interceptors
        builder.setAddDiscoveredInterceptors(false);
        boolean afterDisable = (boolean) flagField.get(builder);
        assertFalse("addDiscoveredInterceptors should be false after disabling", afterDisable);

        // Re‑enable discovered interceptors
        builder.setAddDiscoveredInterceptors(true);
        boolean afterEnable = (boolean) flagField.get(builder);
        assertTrue("addDiscoveredInterceptors should be true after re‑enabling", afterEnable);
    }
}
