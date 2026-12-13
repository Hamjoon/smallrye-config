package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SDTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // 1️⃣  Build a SmallRyeConfig with a single in‑memory ConfigSource
        // -----------------------------------------------------------------
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.int", "42");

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to make sure it wins over any default source
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // add our test source
                .addDefaultSources()          // keep defaults (not required but harmless)
                .addDiscoveredSources()       // keep discovered sources (not required but harmless)
                .addDiscoveredConverters()   // keep discovered converters (not required but harmless)
                .build();

        // --------------------------------------------------------------
        // 2️⃣  Successful conversion using a built‑in Converter<Integer>
        // --------------------------------------------------------------
        Converter<Integer> intConverter = config.getConverter(Integer.class);
        Integer intValue = config.getValue("my.int", intConverter);
        assertEquals("The converted value should be 42", Integer.valueOf(42), intValue);

        // --------------------------------------------------------------
        // 3️⃣  Missing property must result in NoSuchElementException
        // --------------------------------------------------------------
        try {
            config.getValue("does.not.exist", intConverter);
            fail("Expected NoSuchElementException for a missing property");
        } catch (NoSuchElementException expected) {
            // expected – test passes
        }

        // --------------------------------------------------------------
        // 4️⃣  Verify that a custom Converter works (String → Boolean)
        // --------------------------------------------------------------
        ConfigSource boolSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.bool", "true");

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
                return "bool-source";
            }

            @Override
            public int getOrdinal() {
                return 400;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Re‑build config with the extra source
        SmallRyeConfig configWithBool = new SmallRyeConfigBuilder()
                .withSources(source, boolSource)
                .build();

        Converter<Boolean> boolConverter = configWithBool.getConverter(Boolean.class);
        Boolean boolValue = configWithBool.getValue("my.bool", boolConverter);
        assertTrue("The converted boolean value should be true", boolValue);
    }
}
