package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedOptionalValues_24_SBTest {

    @Test
    public void testGetIndexedOptionalValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a ConfigSource with indexed properties "my.prop.0" and
        //    "my.prop.1". The values are simple integers represented as strings.
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.prop.0", "10");
        props.put("my.prop.1", "20");

        ConfigSource source = new ConfigSource() {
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
        };

        // -----------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that uses the above source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 3. Define the converter (String -> Integer) and a collection factory.
        // -----------------------------------------------------------------
        Converter<Integer> intConverter = Converters.newConverter(Integer.class);
        IntFunction<Collection<Integer>> collectionFactory = size -> new ArrayList<>(size);

        // -----------------------------------------------------------------
        // 4. Invoke getIndexedOptionalValues for an existing prefix.
        // -----------------------------------------------------------------
        Optional<Collection<Integer>> optionalValues = config.getIndexedOptionalValues(
                "my.prop", intConverter, collectionFactory);

        // -----------------------------------------------------------------
        // 5. Verify that the Optional is present and contains the expected values.
        // -----------------------------------------------------------------
        assertTrue("Optional should be present when indexed properties exist", optionalValues.isPresent());
        Collection<Integer> values = optionalValues.get();
        assertEquals("Collection should contain exactly two elements", 2, values.size());
        assertTrue("Collection should contain 10", values.contains(10));
        assertTrue("Collection should contain 20", values.contains(20));

        // -----------------------------------------------------------------
        // 6. Invoke getIndexedOptionalValues for a non‑existent prefix – it must
        //    return Optional.empty().
        // -----------------------------------------------------------------
        Optional<Collection<Integer>> missing = config.getIndexedOptionalValues(
                "missing.prop", intConverter, collectionFactory);
        assertFalse("Optional should be empty when no indexed properties are found", missing.isPresent());
    }
}
