package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.IntFunction;
import java.util.Optional;

/**
 * Tests for {@link SmallRyeConfig#getOptionalValues(String, Class, IntFunction)}.
 */
public class SmallRyeConfig_getOptionalValues_22_SBTest {

    /**
     * Verifies that {@code getOptionalValues} returns an {@link Optional} containing a collection
     * when the property is present and an empty {@link Optional} when it is absent.
     */
    @Test
    public void testGetOptionalValues() {
        // ----------------------------------------------------------------------
        // Prepare a SmallRyeConfig with a simple Map‑based ConfigSource
        // ----------------------------------------------------------------------
        Map<String, String> values = new HashMap<>();
        values.put("my.list", "a,b,c"); // comma‑separated list

        ConfigSource mapSource = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "MapConfigSource";
            }

            @Override
            public String getValue(String key) {
                return values.get(key);
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(values);
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // ----------------------------------------------------------------------
        // 1) Property is present – expect a non‑empty Optional with the parsed list
        // ----------------------------------------------------------------------
        IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
        Optional<ArrayList<String>> present = config.getOptionalValues("my.list", String.class, factory);

        assertTrue("Optional should be present for existing property", present.isPresent());
        List<String> expected = Arrays.asList("a", "b", "c");
        assertEquals("Parsed collection does not match expected values", expected, new ArrayList<>(present.get()));

        // ----------------------------------------------------------------------
        // 2) Property is missing – expect an empty Optional
        // ----------------------------------------------------------------------
        Optional<ArrayList<String>> missing = config.getOptionalValues("does.not.exist", String.class, factory);
        assertFalse("Optional should be empty for missing property", missing.isPresent());
    }
}
