package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Collection;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_25_STest {

    @Test
    public void testGetOptionalValues() {
        // --------------------------------------------------------------------
        // 1️⃣  Build a SmallRyeConfig with a simple map‑based ConfigSource.
        // --------------------------------------------------------------------
        Map<String, String> props = Collections.singletonMap("my.list", "alpha,beta,gamma");
        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-map-source";
            }

            @Override
            public int getOrdinal() {
                // low ordinal so it does not override anything else
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)   // use the correct builder method
                .build();

        // --------------------------------------------------------------------
        // 2️⃣  Retrieve the optional collection for an existing key.
        // --------------------------------------------------------------------
        IntFunction<Collection<String>> factory = size -> new ArrayList<>(size);
        Optional<Collection<String>> optValues = config.getOptionalValues("my.list", String.class, factory);

        assertTrue("Optional should be present for existing key", optValues.isPresent());
        Collection<String> values = optValues.get();
        assertEquals("Collection size must match number of CSV entries", 3, values.size());
        // Order is preserved by the default List implementation
        assertTrue(values.contains("alpha"));
        assertTrue(values.contains("beta"));
        assertTrue(values.contains("gamma"));

        // --------------------------------------------------------------------
        // 3️⃣  Retrieve the optional collection for a missing key – expect empty.
        // --------------------------------------------------------------------
        Optional<Collection<String>> missing = config.getOptionalValues("does.not.exist", String.class, factory);
        assertFalse("Optional should be empty for missing key", missing.isPresent());
    }
}
