package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredSources()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredSources_2_SBTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        // Create a fresh builder – by default the flag should be false.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the internal flag is initially false.
        assertFalse("addDiscoveredSources flag should be false before invocation",
                (boolean) getAddDiscoveredSourcesFlag(builder));

        // Call the method under test and capture the returned builder.
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();

        // The method must be fluent – it should return the same instance.
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // After the call the internal flag must be true.
        assertTrue("addDiscoveredSources flag should be true after invocation",
                (boolean) getAddDiscoveredSourcesFlag(builder));
    }

    /**
     * Uses reflection to read the private {@code addDiscoveredSources} field from
     * {@link SmallRyeConfigBuilder}. This allows us to verify the side‑effect of the
     * {@code addDiscoveredSources()} method without relying on implementation details
     * other than the field name.
     *
     * @param builder the builder instance
     * @return the value of the {@code addDiscoveredSources} field
     * @throws Exception if reflection fails
     */
    private static Object getAddDiscoveredSourcesFlag(SmallRyeConfigBuilder builder) throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        field.setAccessible(true);
        return field.get(builder);
    }
}
