package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredConverters(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredConverters_68_STest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add discovered converters
        assertTrue("Default should be true", getAddDiscoveredConverters(builder));

        // Disable discovered converters
        builder.setAddDiscoveredConverters(false);
        assertFalse("After disabling, should be false", getAddDiscoveredConverters(builder));

        // Re‑enable discovered converters
        builder.setAddDiscoveredConverters(true);
        assertTrue("After re‑enabling, should be true", getAddDiscoveredConverters(builder));
    }

    /**
     * Uses reflection to read the private {@code addDiscoveredConverters} field from
     * {@link SmallRyeConfigBuilder}.
     *
     * @param builder the builder instance
     * @return the current value of the {@code addDiscoveredConverters} flag
     * @throws Exception if reflection fails
     */
    private static boolean getAddDiscoveredConverters(SmallRyeConfigBuilder builder) throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredConverters");
        field.setAccessible(true);
        return field.getBoolean(builder);
    }
}
