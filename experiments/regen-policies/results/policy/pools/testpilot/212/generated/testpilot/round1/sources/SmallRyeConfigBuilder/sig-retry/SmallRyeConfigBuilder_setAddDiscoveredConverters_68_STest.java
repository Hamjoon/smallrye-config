package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredConverters(boolean)}.
 *
 * The default value of {@code addDiscoveredConverters} in {@link SmallRyeConfigBuilder}
 * is {@code false}. The test therefore asserts the correct default and verifies that
 * the setter correctly toggles the flag.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredConverters_68_STest {

    @Test
    public void testSetAddDiscoveredConverters() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should NOT add discovered converters
        assertFalse("Default should be false", getAddDiscoveredConverters(builder));

        // Disable discovered converters (no‑op, already false)
        builder.setAddDiscoveredConverters(false);
        assertFalse("After disabling, should still be false", getAddDiscoveredConverters(builder));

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
