package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.NoSuchElementException;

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
        ConfigValue cvSuccess = Mockito.mock(ConfigValue.class);
        Mockito.when(cvSuccess.getValue()).thenReturn("123");
        Mockito.when(cvSuccess.getNameProfiled()).thenReturn("my.prop");
        Mockito.when(cvSuccess.hasProblems()).thenReturn(false);
        Mockito.when(cvSuccess.getProblems()).thenReturn(Collections.emptyList());
        Mockito.when(cvSuccess.noProblems()).thenReturn(cvSuccess);

        Integer intResult = config.convertValue(cvSuccess, Converters.newConverter(Integer.class));
        assertEquals(Integer.valueOf(123), intResult);

        // -----------------------------------------------------------------
        // 2. Illegal conversion – the underlying converter throws IllegalArgumentException
        // -----------------------------------------------------------------
        ConfigValue cvBad = Mockito.mock(ConfigValue.class);
        Mockito.when(cvBad.getValue()).thenReturn("abc");
        Mockito.when(cvBad.getNameProfiled()).thenReturn("my.prop");
        Mockito.when(cvBad.hasProblems()).thenReturn(false);
        Mockito.when(cvBad.getProblems()).thenReturn(Collections.emptyList());
        Mockito.when(cvBad.noProblems()).thenReturn(cvBad);

        try {
            config.convertValue(cvBad, Converters.newConverter(Integer.class));
            fail("Expected a ConfigException due to conversion failure");
        } catch (Exception e) {
            // The method wraps the IllegalArgumentException in a ConfigException
            assertThat(e, Matchers.instanceOf(ConfigException.class));
        }

        // -----------------------------------------------------------------
        // 3. Property not defined (null value) – converter cannot handle empty string
        // -----------------------------------------------------------------
        ConfigValue cvNull = Mockito.mock(ConfigValue.class);
        Mockito.when(cvNull.getValue()).thenReturn(null);
        Mockito.when(cvNull.getNameProfiled()).thenReturn("my.prop");
        Mockito.when(cvNull.hasProblems()).thenReturn(false);
        Mockito.when(cvNull.getProblems()).thenReturn(Collections.emptyList());
        Mockito.when(cvNull.noProblems()).thenReturn(cvNull);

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

        ConfigValue cvNonNull = Mockito.mock(ConfigValue.class);
        Mockito.when(cvNonNull.getValue()).thenReturn("something");
        Mockito.when(cvNonNull.getNameProfiled()).thenReturn("my.prop");
        Mockito.when(cvNonNull.hasProblems()).thenReturn(false);
        Mockito.when(cvNonNull.getProblems()).thenReturn(Collections.emptyList());
        Mockito.when(cvNonNull.noProblems()).thenReturn(cvNonNull);

        try {
            config.convertValue(cvNonNull, nullReturningConverter);
            fail("Expected a ConfigException because the converter returned null");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(ConfigException.class));
        }
    }
}
