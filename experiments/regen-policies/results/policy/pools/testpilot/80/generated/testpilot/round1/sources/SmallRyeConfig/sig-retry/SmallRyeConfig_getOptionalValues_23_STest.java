package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.sources.MapConfigSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_23_STest {

    @Test
    public void testGetOptionalValues() {
        // Build a config with a known comma‑separated property using a MapConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(Collections.singletonMap("my.list", "a,b,c")))
                .build();

        // Capture the size passed to the collection factory
        final int[] capturedSize = new int[1];
        IntFunction<List<String>> factory = size -> {
            capturedSize[0] = size;
            return new ArrayList<>(size);
        };

        // Retrieve the optional collection
        Optional<List<String>> optionalValues = config.getOptionalValues("my.list", String.class, factory);

        // Verify that the optional is present and contains the expected values
        assertTrue("Optional should be present", optionalValues.isPresent());
        List<String> values = optionalValues.get();
        assertEquals("Collection size should be 3", 3, values.size());
        assertEquals("First element should be 'a'", "a", values.get(0));
        assertEquals("Second element should be 'b'", "b", values.get(1));
        assertEquals("Third element should be 'c'", "c", values.get(2));

        // Verify that the factory received the correct size
        assertEquals("Factory should have been called with size 3", 3, capturedSize[0]);

        // Verify behaviour when the property is missing
        Optional<List<String>> missing = config.getOptionalValues("missing.list", String.class, ArrayList::new);
        assertFalse("Optional should be empty for a missing property", missing.isPresent());
    }
}
