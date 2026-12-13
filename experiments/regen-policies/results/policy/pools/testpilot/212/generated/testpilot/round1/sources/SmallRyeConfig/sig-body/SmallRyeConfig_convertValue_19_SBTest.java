package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#convertValue(ConfigValue, Converter)}.
 */
public class SmallRyeConfig_convertValue_19_SBTest {

    @Test
    public void testConvertValue() {
        // Build a minimal SmallRyeConfig instance (no custom sources needed for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -----------------------------------------------------------------
        // 1. Successful conversion of a normal String value to Integer
        // -----------------------------------------------------------------
        ConfigValue goodValue = Mockito.mock(ConfigValue.class);
        Mockito.when(goodValue.hasProblems()).thenReturn(false);
        Mockito.when(goodValue.getProblems()).thenReturn(Collections.emptyList());
        Mockito.when(goodValue.getValue()).thenReturn("42");
        Mockito.when(goodValue.getNameProfiled()).thenReturn("test.prop");
        Mockito.when(goodValue.noProblems()).thenReturn(goodValue);

        Converter<Integer> intConverter = Integer::valueOf;
        Integer result = config.convertValue(goodValue, intConverter);
        assertEquals(Integer.valueOf(42), result);

        // -----------------------------------------------------------------
        // 2. Conversion when the underlying value is null and the converter is optional
        // -----------------------------------------------------------------
        ConfigValue nullValue = Mockito.mock(ConfigValue.class);
        Mockito.when(nullValue.hasProblems()).thenReturn(false);
        Mockito.when(nullValue.getProblems()).thenReturn(Collections.emptyList());
        Mockito.when(nullValue.getValue()).thenReturn(null);
        Mockito.when(nullValue.getNameProfiled()).thenReturn("null.prop");
        Mockito.when(nullValue.noProblems()).thenReturn(nullValue);

        Converter<Optional<Integer>> optionalIntConverter = Converters.optionalConverter(Integer.class);
        Optional<Integer> optionalResult = config.convertValue(nullValue, optionalIntConverter);
        assertTrue("Optional converter should return empty when source value is null", optionalResult.isEmpty());

        // -----------------------------------------------------------------
        // 3. Conversion failure – the underlying converter throws IllegalArgumentException
        //    which must be wrapped into a ConfigException by SmallRyeConfig
        // -----------------------------------------------------------------
        ConfigValue badValue = Mockito.mock(ConfigValue.class);
        Mockito.when(badValue.hasProblems()).thenReturn(false);
        Mockito.when(badValue.getProblems()).thenReturn(Collections.emptyList());
        Mockito.when(badValue.getValue()).thenReturn("not-an-int");
        Mockito.when(badValue.getNameProfiled()).thenReturn("bad.prop");
        Mockito.when(badValue.noProblems()).thenReturn(badValue);

        try {
            config.convertValue(badValue, intConverter);
            fail("Expected a ConfigException because the converter cannot parse the value");
        } catch (Exception e) {
            // The method should wrap the IllegalArgumentException into a ConfigException
            assertTrue("Exception should be a ConfigException", e instanceof ConfigException);
            // The message should contain the property name for easier debugging
            assertThat(e.getMessage(), containsString("bad.prop"));
        }

        // -----------------------------------------------------------------
        // 4. When ConfigValue reports problems and the converter is NOT optional,
        //    the first problem's exception (if present) should be re‑thrown.
        //    Here we simulate a problem that carries a NoSuchElementException.
        // -----------------------------------------------------------------
        ConfigValue problemValue = Mockito.mock(ConfigValue.class);
        ConfigValue.Problem mockProblem = Mockito.mock(ConfigValue.Problem.class);
        NoSuchElementException problemException = new NoSuchElementException("simulated problem");
        Mockito.when(mockProblem.getException()).thenReturn(Optional.of(problemException));
        Mockito.when(problemValue.hasProblems()).thenReturn(true);
        Mockito.when(problemValue.getProblems()).thenReturn(Collections.singletonList(mockProblem));
        Mockito.when(problemValue.getValue()).thenReturn("ignored");
        Mockito.when(problemValue.getNameProfiled()).thenReturn("problem.prop");
        Mockito.when(problemValue.noProblems()).thenReturn(problemValue);

        try {
            config.convertValue(problemValue, intConverter);
            fail("Expected the problem's exception to be re‑thrown");
        } catch (Exception e) {
            assertSame("The original problem exception should be re‑thrown", problemException, e);
        }
    }
}
