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
        // Create a new builder – by default the builder should add system sources.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("addSystemSources should be true by default", builder.isAddSystemSources());

        // Use reflection to flip the private field 'addSystemSources' to false.
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addSystemSources");
        field.setAccessible(true);
        field.set(builder, false);

        // Verify that the getter now reports the changed value.
        assertFalse("addSystemSources should reflect the value set via reflection", builder.isAddSystemSources());
    }
}
