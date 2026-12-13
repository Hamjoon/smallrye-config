package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedValues_5_SBTest {

    @Test
    public void testGetIndexedValues() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig with an in‑memory ConfigSource that
        //    contains indexed properties: "my.prop[0]" and "my.prop[1]".
        // -----------------------------------------------------------------
        ConfigSource inMemory = new ConfigSource() {
            private final Map<String, String> props = Map.of(
                    "my.prop[0]", "first",
                    "my.prop[1]", "second"
            );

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
                return "inMemoryTestSource";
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
                .withSources(inMemory)
                .build();

        // -----------------------------------------------------------------
        // 2. Retrieve the indexed values using a String converter and an
        //    ArrayList factory.
        // -----------------------------------------------------------------
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        // Simple identity converter for String values
        List<String> values = config.getIndexedValues(
                "my.prop",
                (String s) -> s,
                factory
        );

        // Expected order is the natural index order: 0, then 1.
        List<String> expected = List.of("first", "second");
        assertEquals("Indexed values should be returned in index order", expected, values);

        // -----------------------------------------------------------------
        // 3. Verify that a missing indexed property results in
        //    NoSuchElementException.
        // -----------------------------------------------------------------
        try {
            config.getIndexedValues(
                    "non.existent",
                    (String s) -> s,
                    factory
            );
            fail("Expected NoSuchElementException for a property name that has no indexed entries");
        } catch (NoSuchElementException e) {
            // Expected – optionally verify the message contains the property name.
            assertTrue(e.getMessage().contains("non.existent"));
        }
    }
}
