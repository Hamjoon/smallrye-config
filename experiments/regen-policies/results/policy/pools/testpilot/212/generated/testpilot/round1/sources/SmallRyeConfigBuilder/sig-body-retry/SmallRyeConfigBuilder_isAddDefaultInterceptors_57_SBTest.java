package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_57_SBTest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // Create a fresh builder – the current default is *not* to add the default interceptors.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse("By default SmallRyeConfigBuilder should NOT add default interceptors",
                builder.isAddDefaultInterceptors());

        // Flip the internal flag via reflection to simulate a user enabling the default interceptors.
        try {
            java.lang.reflect.Field field = SmallRyeConfigBuilder.class
                    .getDeclaredField("addDefaultInterceptors");
            field.setAccessible(true);
            field.setBoolean(builder, true);
        } catch (Exception e) {
            fail("Unable to modify addDefaultInterceptors flag via reflection: " + e);
        }

        // Verify that the getter now reflects the changed state.
        assertTrue("After enabling, isAddDefaultInterceptors() should return true",
                builder.isAddDefaultInterceptors());
    }
}
