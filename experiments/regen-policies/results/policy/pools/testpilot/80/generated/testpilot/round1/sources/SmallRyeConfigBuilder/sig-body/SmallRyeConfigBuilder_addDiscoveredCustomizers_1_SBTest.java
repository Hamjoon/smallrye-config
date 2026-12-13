package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredCustomizers()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SBTest {

    @Test
    public void testAddDiscoveredCustomizers() throws Exception {
        // Create a fresh builder – the flag should be false by default.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse("addDiscoveredCustomizers flag should be false before invocation",
                getAddDiscoveredCustomizersFlag(builder));

        // Invoke the method under test.
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // The method must return the same builder instance (fluent API contract).
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // After invocation the internal flag must be true.
        assertTrue("addDiscoveredCustomizers flag should be true after invocation",
                getAddDiscoveredCustomizersFlag(builder));
    }

    /**
     * Uses reflection to read the private {@code addDiscoveredCustomizers} field from
     * {@link SmallRyeConfigBuilder}. This avoids coupling the test to package‑private
     * accessor methods that do not exist.
     *
     * @param builder the builder instance
     * @return the value of the {@code addDiscoveredCustomizers} field
     * @throws Exception if reflection fails
     */
    private static boolean getAddDiscoveredCustomizersFlag(SmallRyeConfigBuilder builder) throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
        field.setAccessible(true);
        return field.getBoolean(builder);
    }
}
