package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_SDTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // Stub the delegate to return a known value when called with the trimmed string
        Mockito.when(delegate.convert("trimmed")).thenReturn("converted");

        // Act: obtain the trimming converter and invoke it with a string that has surrounding whitespace
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert("  trimmed  ");

        // Assert: the delegate should have been called with the trimmed value
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(delegate).convert(captor.capture());
        assertThat("Delegate should receive trimmed string", captor.getValue(), is("trimmed"));
        // The result should be whatever the delegate returned
        assertEquals("converted", result);

        // Additional check: passing null should return null and not invoke the delegate
        Mockito.reset(delegate);
        assertNull("Converter should return null for null input", trimmingConverter.convert(null));
        Mockito.verifyZeroInteractions(delegate);
    }
}
