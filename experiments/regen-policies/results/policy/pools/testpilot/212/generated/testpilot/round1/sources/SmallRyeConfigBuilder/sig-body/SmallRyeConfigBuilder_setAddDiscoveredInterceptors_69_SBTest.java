package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_69_SBTest {

    @Test
    public void testSetAddDiscoveredInterceptors() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // default should be true (as per SmallRyeConfigBuilder implementation)
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        assertTrue("Default addDiscoveredInterceptors should be true", (boolean) flagField.get(builder));

        // set to false and verify the returned builder is the same instance
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredInterceptors(false);
        assertSame("setAddDiscoveredInterceptors should return the same builder instance", builder, returned);
        assertFalse("addDiscoveredInterceptors should be false after setter", (boolean) flagField.get(builder));

        // set back to true and verify
        builder.setAddDiscoveredInterceptors(true);
        assertTrue("addDiscoveredInterceptors should be true after setter", (boolean) flagField.get(builder));
    }
}
