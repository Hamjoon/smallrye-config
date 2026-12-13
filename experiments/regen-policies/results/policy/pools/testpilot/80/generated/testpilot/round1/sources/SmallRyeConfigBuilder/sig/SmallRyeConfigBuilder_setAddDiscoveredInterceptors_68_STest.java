package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_68_STest {

    @Test
    public void testSetAddDiscoveredInterceptors() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Disable discovered interceptors and verify the internal flag
        builder.setAddDiscoveredInterceptors(false);
        try {
            Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
            flagField.setAccessible(true);
            assertFalse("addDiscoveredInterceptors should be false after disabling", (Boolean) flagField.get(builder));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking addDiscoveredInterceptors flag: " + e);
        }

        // Enable discovered interceptors and verify the internal flag
        builder.setAddDiscoveredInterceptors(true);
        try {
            Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
            flagField.setAccessible(true);
            assertTrue("addDiscoveredInterceptors should be true after enabling", (Boolean) flagField.get(builder));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking addDiscoveredInterceptors flag: " + e);
        }
    }
}
