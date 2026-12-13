package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredSources()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredSources_2_SBUTest {

    @Test
    public void testAddDiscoveredSources() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The builder should start with the flag disabled
        assertFalse("addDiscoveredSources flag should be false before invocation",
                getAddDiscoveredSourcesFlag(builder));

        // Invoke the method under test
        builder.addDiscoveredSources();

        // The flag must now be true
        assertTrue("addDiscoveredSources flag should be true after invocation",
                getAddDiscoveredSourcesFlag(builder));
    }

    /**
     * Uses reflection to read the private {@code addDiscoveredSources} flag from {@link SmallRyeConfigBuilder}.
     *
     * @param builder the builder instance
     * @return the value of the private {@code addDiscoveredSources} field
     * @throws Exception if reflection fails
     */
    private static boolean getAddDiscoveredSourcesFlag(SmallRyeConfigBuilder builder) throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSources");
        field.setAccessible(true);
        return field.getBoolean(builder);
    }
}
