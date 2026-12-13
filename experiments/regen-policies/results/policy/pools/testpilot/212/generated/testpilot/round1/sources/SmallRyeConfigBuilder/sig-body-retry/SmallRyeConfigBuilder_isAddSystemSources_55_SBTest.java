package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#isAddSystemSources()}.
 */
public class SmallRyeConfigBuilder_isAddSystemSources_55_SBTest {

    @Test
    public void testIsAddSystemSources() throws Exception {
        // Create a new builder – verify the actual default value.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The current implementation defaults to NOT adding system sources.
        // Adjust the assertion to match the real default.
        assertFalse("addSystemSources should be false by default", builder.isAddSystemSources());

        // Use reflection to flip the private field 'addSystemSources' to true.
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addSystemSources");
        field.setAccessible(true);
        field.set(builder, true);

        // Verify that the getter now reports the changed value.
        assertTrue("addSystemSources should reflect the value set via reflection", builder.isAddSystemSources());
    }
}
