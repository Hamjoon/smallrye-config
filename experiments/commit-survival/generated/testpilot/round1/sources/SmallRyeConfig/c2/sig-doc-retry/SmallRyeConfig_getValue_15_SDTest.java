package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Converter)}.
 */
public class SmallRyeConfig_getValue_15_SDTest {

    @Test
    public void testGetValue() {
        // --------------------------------------------------------------------
        // 1. Build a SmallRyeConfig with a simple Map‑based ConfigSource
        // --------------------------------------------------------------------
        Map<String, String> props = Collections.singletonMap("my.int", "42");
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return props;
                    }

                    @Override
                    public String getValue(String name) {
                        return props.get(name);
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        // --------------------------------------------------------------------
        // 2. Verify that the built‑in INTEGER converter works
        // --------------------------------------------------------------------
        Integer intValue = config.getValue("my.int", Converters.INTEGER);
        assertEquals(Integer.valueOf(42), intValue);

        // --------------------------------------------------------------------
        // 3. Verify a custom converter (String → upper‑case) works
        // --------------------------------------------------------------------
        // Add another property for the custom test
        Map<String, String> moreProps = Collections.singletonMap("greeting", "hello");
        SmallRyeConfig config2 = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return moreProps;
                    }

                    @Override
                    public String getValue(String name) {
                        return moreProps.get(name);
                    }

                    @Override
                    public String getName() {
                        return "custom-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        Converter<String> upperCaseConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value == null ? null : value.toUpperCase();
            }
        };
        String upper = config2.getValue("greeting", upperCaseConverter);
        assertEquals("HELLO", upper);

        // --------------------------------------------------------------------
        // 4. Verify that a missing property triggers NoSuchElementException
        // --------------------------------------------------------------------
        try {
            config.getValue("does.not.exist", Converters.STRING);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected – test passes
        }
    }
}
