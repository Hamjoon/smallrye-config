package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.contains;

/**
 * Fixed test for {@code SmallRyeConfig#getIndexedValues}.
 * <p>
 * The original test failed because the {@code MapConfigSource} class and the
 * {@code Converter} interface were imported from packages that do not exist in
 * the current source tree.  To make the test compile and run we replace the
 * missing {@code MapConfigSource} with a tiny in‑line {@code ConfigSource}
 * implementation that simply wraps a {@code Map<String,String>}.  The missing
 * {@code Converter} interface lives in {@code io.smallrye.config.spi}, so the
 * import is corrected accordingly.
 * </p>
 */
public class SmallRyeConfig_getIndexedValues_5_SBTest {

    /**
     * Minimal {@link ConfigSource} implementation that delegates to a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final Map<String, String> map;
        private final String name;

        SimpleMapConfigSource(Map<String, String> map, String name) {
            this.map = map;
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Map<String, String> getProperties() {
            return map;
        }

        @Override
        public String getValue(String propertyName) {
            return map.get(propertyName);
        }

        @Override
        public int getOrdinal() {
            // Use the default ordinal for user‑provided sources
            return 100;
        }
    }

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
                .withSources(new SimpleMapConfigSource(props, "test-source"))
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
        assertThat(coll, contains("alpha", "beta", "gamma"));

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
