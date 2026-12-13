package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class Converters_newOptionalLongConverter_9_STest {

    @Test
    public void testNewOptionalLongConverter() {
        // Arrange: create a mock delegate converter for Long
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);

        // Define behaviour of the delegate
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        Mockito.when(delegate.convert("")).thenReturn(null);
        Mockito.when(delegate.convert(null)).thenReturn(null);

        // Act: obtain the OptionalLong converter
        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // Assert: normal conversion yields a present OptionalLong
        OptionalLong resultPresent = optionalLongConverter.convert("123");
        assertTrue("OptionalLong should be present for a valid number", resultPresent.isPresent());
        assertEquals("Converted value should match the delegate's Long value", 123L, resultPresent.getAsLong());

        // Assert: empty string (or null) yields an empty OptionalLong
        OptionalLong resultEmpty = optionalLongConverter.convert("");
        assertFalse("OptionalLong should be empty when delegate returns null", resultEmpty.isPresent());

        OptionalLong resultNull = optionalLongConverter.convert(null);
        assertFalse("OptionalLong should be empty when input is null", resultNull.isPresent());

        // Verify that the delegate was invoked with the expected arguments
        Mockito.verify(delegate).convert("123");
        Mockito.verify(delegate).convert("");
        Mockito.verify(delegate).convert(null);
    }
}
