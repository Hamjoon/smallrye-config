package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Converters_patternValidatingConverter_27_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a delegate that simply parses an integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) mock(Converter.class);
        when(delegate.convert("123")).thenReturn(123);

        // The wrapper should accept only digits
        Converter<Integer> wrapper = Converters.patternValidatingConverter(delegate, "\\d+");

        // Act & Assert – matching value
        Integer result = wrapper.convert("123");
        assertEquals(Integer.valueOf(123), result);
        verify(delegate, times(1)).convert("123");

        // Act & Assert – non‑matching value should cause an IllegalArgumentException
        try {
            wrapper.convert("abc");
            fail("Expected IllegalArgumentException for pattern mismatch");
        } catch (IllegalArgumentException e) {
            // the message is produced by ConfigMessages; we only assert it mentions the value and pattern
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString("abc"),
                    Matchers.containsString("\\d+")
            ));
        }

        // The delegate must not be invoked for the invalid input
        verify(delegate, never()).convert("abc");
    }
}
