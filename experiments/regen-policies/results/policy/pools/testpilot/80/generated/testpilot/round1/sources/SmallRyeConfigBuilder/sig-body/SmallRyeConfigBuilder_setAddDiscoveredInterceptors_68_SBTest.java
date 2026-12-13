package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredInterceptors(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_68_SBTest {

    @Test
    public void testSetAddDiscoveredInterceptors() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // default value is true (as per the implementation); verify we can change it to false
        builder.setAddDiscoveredInterceptors(false);
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        f.setAccessible(true);
        boolean valueAfterFalse = (boolean) f.get(builder);
        assertFalse("addDiscoveredInterceptors should be false after calling setAddDiscoveredInterceptors(false)", valueAfterFalse);

        // now set it back to true and verify
        builder.setAddDiscoveredInterceptors(true);
        boolean valueAfterTrue = (boolean) f.get(builder);
        assertTrue("addDiscoveredInterceptors should be true after calling setAddDiscoveredInterceptors(true)", valueAfterTrue);
    }
}
