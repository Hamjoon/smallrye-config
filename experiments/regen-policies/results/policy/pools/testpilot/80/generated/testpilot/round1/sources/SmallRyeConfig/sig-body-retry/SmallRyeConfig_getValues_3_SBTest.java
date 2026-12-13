package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;   // corrected import
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getValues_3_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a config source with a comma‑separated list
        MapConfigSource source = new MapConfigSource(
                Collections.singletonMap("my.list", "10,20,30"),
                "test-source",
                100);

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Verify that the IntFunction receives the correct size and that the returned collection
        // contains the expected converted values.
        IntFunction<List<Integer>> factory = size -> {
            // The size supplied to the factory must match the number of items in the list
            assertEquals("Factory should receive the correct size", 3, size);
            return new ArrayList<>(size);
        };

        Collection<Integer> values = config.getValues("my.list", Integer.class, factory);

        // The collection should contain the three integer values in order
        assertThat(values, contains(10, 20, 30));

        // The concrete collection type should be an ArrayList (as created by the factory)
        assertTrue("Returned collection should be an ArrayList", values instanceof ArrayList);
    }
}
