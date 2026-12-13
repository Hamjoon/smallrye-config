package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@code SmallRyeConfigBuilder#addDiscoveredConverters()} method.
 *
 * The test verifies two things:
 * <ul>
 *   <li>The method returns the same {@code SmallRyeConfigBuilder} instance (fluent API).</li>
 *   <li>After invoking the method the internal {@code converters} collection is non‑null
 *       and contains at least one element (the builder discovers the default converters).</li>
 * </ul>
 *
 * The test uses reflection to inspect the private {@code converters} field because the
 * builder does not expose it via a public API.
 */
public class SmallRyeConfigBuilder_addDiscoveredConverters_3_STest {

    @Test
    public void testAddDiscoveredConverters() throws Exception {
        // Create a fresh builder – it should start with an empty converters list.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private 'converters' field via reflection.
        Field convertersField = SmallRyeConfigBuilder.class.getDeclaredField("converters");
        convertersField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Object> before = (List<Object>) convertersField.get(builder);
        assertNotNull("Converters list should be instantiated even before discovery", before);
        int sizeBefore = before.size();

        // Invoke the method under test.
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // Verify fluent return.
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);

        // Re‑read the converters list after discovery.
        @SuppressWarnings("unchecked")
        List<Object> after = (List<Object>) convertersField.get(builder);
        assertNotNull("Converters list must not be null after discovery", after);
        int sizeAfter = after.size();

        // The size must have increased (or at least stayed the same if defaults were already present).
        assertTrue("Converters list should contain at least one element after discovery",
                sizeAfter > sizeBefore || sizeAfter > 0);
    }
}
