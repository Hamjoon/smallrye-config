package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Comparator;

public class Converters_minimumValueStringConverter_17_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // Arrange: a comparator for Integer and a mock delegate that parses strings to Integer
        Comparator<Integer> comparator = Integer::compareTo;
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Act: create an inclusive minimum‑value converter with minimum = "10"
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                comparator, delegate, "10", true);

        // Verify that the delegate was used to convert the supplied minimum value during creation
        Mockito.verify(delegate, Mockito.times(1)).convert("10");

        // Assert: values equal to or greater than 10 are accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        assertEquals(Integer.valueOf(11), inclusiveConverter.convert("11"));

        // Assert: a value below the minimum causes an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected – optionally check message contains the minimum value
            assertTrue(expected.getMessage().contains("10"));
        }

        // Act: create an exclusive minimum‑value converter with the same minimum = "10"
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                comparator, delegate, "10", false);

        // Assert: the exact minimum value is now rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected – optionally check message contains the minimum value
            assertTrue(expected.getMessage().contains("10"));
        }

        // Assert: values greater than the minimum are still accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));
    }
}
