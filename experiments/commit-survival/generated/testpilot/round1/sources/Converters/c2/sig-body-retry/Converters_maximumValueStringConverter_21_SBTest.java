package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_21_SBTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- arrange -------------------------------------------------------
        // a simple Integer converter that we can spy on
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // delegate.convert should behave like Integer.valueOf
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        Comparator<Integer> comparator = Integer::compareTo;
        String maxString = "10";

        // ----- act -----------------------------------------------------------
        // inclusive = false
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, maxString, false);

        // inclusive = true
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, maxString, true);

        // ----- assert ---------------------------------------------------------
        // verify that the delegate was used to convert the maximum value during creation
        Mockito.verify(delegate).convert(maxString);

        // a value below the maximum should be accepted by both converters
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));

        // when inclusive = false, the exact maximum should be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to maximum when exclusive");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // when inclusive = true, the exact maximum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
    }
}
