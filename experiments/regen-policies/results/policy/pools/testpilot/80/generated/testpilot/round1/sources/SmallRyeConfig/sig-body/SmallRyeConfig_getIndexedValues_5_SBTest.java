package io.smallrye.config;

import io.smallrye.config.source.MapConfigSource;
import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedValues_5_SBTest {

    @Test
    public void testGetIndexedValues() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig containing indexed properties
        // -----------------------------------------------------------------
        Map<String, String> props = Map.of(
                "my.prop[0]", "alpha",
                "my.prop[1]", "beta",
                "my.prop[2]", "gamma"
        );
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(props, "test-source"))
                .build();

        // -----------------------------------------------------------------
        // 2. Retrieve the indexed values as a List<String>
        // -----------------------------------------------------------------
        Converter<String> stringConverter = Converters::toString;
        IntFunction<List<String>> listFactory = size -> new ArrayList<>(size);

        List<String> values = config.getIndexedValues("my.prop", stringConverter, listFactory);

        // Verify that the collection contains the expected values in order
        assertEquals(3, values.size());
        assertEquals("alpha", values.get(0));
        assertEquals("beta", values.get(1));
        assertEquals("gamma", values.get(2));

        // -----------------------------------------------------------------
        // 3. Verify that a different collection type works (e.g., ArrayList)
        // -----------------------------------------------------------------
        IntFunction<Collection<String>> collFactory = size -> new ArrayList<>(size);
        Collection<String> coll = config.getIndexedValues("my.prop", stringConverter, collFactory);
        assertTrue(coll instanceof ArrayList);
        assertThat(coll, org.hamcrest.Matchers.contains("alpha", "beta", "gamma"));

        // -----------------------------------------------------------------
        // 4. When no indexed properties exist, a NoSuchElementException must be thrown
        // -----------------------------------------------------------------
        try {
            config.getIndexedValues("non.existent", stringConverter, listFactory);
            fail("Expected NoSuchElementException for missing indexed property");
        } catch (NoSuchElementException e) {
            // expected – message should contain the property name
            assertTrue(e.getMessage().contains("non.existent"));
        }
    }
}
