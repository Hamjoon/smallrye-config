package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_25_SBTest {

    /**
     * Verifies that {@code SmallRyeConfig#getOptionalValues(String, Class<T>, IntFunction<C>)}
     * correctly returns an {@link Optional} containing a collection of converted values when the
     * property is present, and {@link Optional#empty()} when the property is absent.
     */
    @Test
    public void testGetOptionalValues() {
        // ----------------------------------------------------------------------
        // 1. Build a SmallRyeConfig with a simple Map‑based ConfigSource
        // ----------------------------------------------------------------------
        Map<String, String> props = Map.of(
                // a comma‑separated list of strings
                "my.list", "alpha,beta,gamma",
                // a comma‑separated list of integers
                "my.numbers", "1,2,3"
        );

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // ----------------------------------------------------------------------
        // 2. Retrieve a List<String> using getOptionalValues
        // ----------------------------------------------------------------------
        IntFunction<ArrayList<String>> listFactory = ArrayList::new;
        Optional<ArrayList<String>> optList = config.getOptionalValues("my.list", String.class, listFactory);
        assertTrue("Optional should be present for existing property", optList.isPresent());

        List<String> expectedStrings = List.of("alpha", "beta", "gamma");
        assertEquals("Collected values must match the split string values", expectedStrings, optList.get());

        // ----------------------------------------------------------------------
        // 3. Retrieve a Set<Integer> using getOptionalValues
        // ----------------------------------------------------------------------
        IntFunction<HashSet<Integer>> setFactory = HashSet::new;
        Optional<HashSet<Integer>> optSet = config.getOptionalValues("my.numbers", Integer.class, setFactory);
        assertTrue("Optional should be present for existing numeric property", optSet.isPresent());

        Set<Integer> expectedInts = Set.of(1, 2, 3);
        assertEquals("Collected integer values must be correctly converted", expectedInts, optSet.get());

        // ----------------------------------------------------------------------
        // 4. Verify behaviour when the property does not exist
        // ----------------------------------------------------------------------
        Optional<ArrayList<String>> missing = config.getOptionalValues("non.existent", String.class, listFactory);
        assertFalse("Optional should be empty for a missing property", missing.isPresent());
    }
}
