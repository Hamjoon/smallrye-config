package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigException;
import io.smallrye.config.ConfigValueImpl;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link SmallRyeConfig#convertValue(ConfigValue, Converter)}.
 */
public class SmallRyeConfig_convertValue_17_SBDTest {

    @Test
    public void testConvertValue() {
        // Build a minimal SmallRyeConfig instance (no real sources needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -----------------------------------------------------------------
        // 1. Successful conversion of a valid integer string
        // -----------------------------------------------------------------
        ConfigValueImpl cvSuccess = new ConfigValueImpl(
                "my.prop",          // name
                "123",              // value
                0,                  // ordinal
                "source",           // source name
                0,                  // source ordinal
                Collections.emptyList() // problems
        );

        Integer intResult = config.convertValue(cvSuccess, Converters.newConverter(Integer.class));
        assertEquals(Integer.valueOf(123), intResult);

        // -----------------------------------------------------------------
        // 2. Illegal conversion – the underlying converter throws IllegalArgumentException
        // -----------------------------------------------------------------
        ConfigValueImpl cvBad = new ConfigValueImpl(
                "my.prop",
                "abc",
                0,
                "source",
                0,
                Collections.emptyList()
        );

        try {
            config.convertValue(cvBad, Converters.newConverter(Integer.class));
            fail("Expected a ConfigException due to conversion failure");
        } catch (Exception e) {
            // The method wraps the IllegalArgumentException in a ConfigException
            assertThat(e, instanceOf(ConfigException.class));
        }

        // -----------------------------------------------------------------
        // 3. Property not defined (null value) – converter cannot handle empty string
        // -----------------------------------------------------------------
        ConfigValueImpl cvNull = new ConfigValueImpl(
                "my.prop",
                null,
                0,
                "source",
                0,
                Collections.emptyList()
        );

        try {
            config.convertValue(cvNull, Converters.newConverter(Integer.class));
            fail("Expected NoSuchElementException because the property is missing");
        } catch (NoSuchElementException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // 4. Converter returns null – should result in a ConfigException
        // -----------------------------------------------------------------
        Converter<String> nullReturningConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return null; // deliberately return null
            }
        };

        ConfigValueImpl cvNonNull = new ConfigValueImpl(
                "my.prop",
                "something",
                0,
                "source",
                0,
                Collections.emptyList()
        );

        try {
            config.convertValue(cvNonNull, nullReturningConverter);
            fail("Expected a ConfigException because the converter returned null");
        } catch (Exception e) {
            assertThat(e, instanceOf(ConfigException.class));
        }
    }
}
