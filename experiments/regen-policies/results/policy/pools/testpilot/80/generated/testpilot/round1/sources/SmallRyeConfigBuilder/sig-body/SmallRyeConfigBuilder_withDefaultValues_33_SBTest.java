package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValues_33_SBTest {

    @Test
    public void testWithDefaultValues() {
        // Prepare two distinct default value maps
        Map<String, String> defaults1 = new HashMap<>();
        defaults1.put("test.prop.one", "one");
        defaults1.put("test.prop.two", "two");

        Map<String, String> defaults2 = new HashMap<>();
        defaults2.put("test.prop.three", "three");

        // Build the configuration, adding the default maps sequentially
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults1)
                .withDefaultValues(defaults2);

        SmallRyeConfig config = builder.build();

        // Verify that all default values are present in the resulting config
        assertEquals("one", config.getValue("test.prop.one", String.class));
        assertEquals("two", config.getValue("test.prop.two", String.class));
        assertEquals("three", config.getValue("test.prop.three", String.class));

        // Verify that the internal default map contains the merged entries
        // (the builder keeps a copy; we can inspect via reflection as a sanity check)
        try {
            java.lang.reflect.Field field = SmallRyeConfigBuilder.class.getDeclaredField("defaultValues");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> internalMap = (Map<String, String>) field.get(builder);
            assertEquals(3, internalMap.size());
            assertTrue(internalMap.containsKey("test.prop.one"));
            assertTrue(internalMap.containsKey("test.prop.two"));
            assertTrue(internalMap.containsKey("test.prop.three"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access internal defaultValues map: " + e);
        }
    }
}
