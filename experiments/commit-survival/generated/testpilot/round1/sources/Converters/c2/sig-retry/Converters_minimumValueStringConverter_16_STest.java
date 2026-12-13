package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- arrange -------------------------------------------------------
        // a mock delegate that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> mockDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(mockDelegate.convert(Mockito.anyString()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // inclusive minimum = 10
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(mockDelegate, "10", true);
        // exclusive minimum = 10
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(mockDelegate, "10", false);

        // ----- act & assert (inclusive) --------------------------------------
        // value equal to the minimum (inclusive) should be accepted
        Integer resultInclusiveEqual = inclusiveConverter.convert("10");
        assertEquals(Integer.valueOf(10), resultInclusiveEqual);
        Mockito.verify(mockDelegate).convert("10");

        // value greater than the minimum should be accepted
        Integer resultInclusiveGreater = inclusiveConverter.convert("15");
        assertEquals(Integer.valueOf(15), resultInclusiveGreater);
        Mockito.verify(mockDelegate).convert("15");

        // value lower than the minimum should cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
        Mockito.verify(mockDelegate).convert("9");

        // ----- act & assert (exclusive) --------------------------------------
        // value equal to the minimum (exclusive) should cause an exception
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
        Mockito.verify(mockDelegate).convert("10");

        // value greater than the minimum should be accepted
        Integer resultExclusiveGreater = exclusiveConverter.convert("20");
        assertEquals(Integer.valueOf(20), resultExclusiveGreater);
        Mockito.verify(mockDelegate).convert("20");
    }
}
