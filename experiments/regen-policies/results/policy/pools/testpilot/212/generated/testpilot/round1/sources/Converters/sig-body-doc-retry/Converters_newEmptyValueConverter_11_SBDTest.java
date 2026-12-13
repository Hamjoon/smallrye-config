package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- Scenario 1: non‑null empty value -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("foo")).thenReturn("FOO");

        Converter<String> withEmpty = Converters.newEmptyValueConverter(delegate, "EMPTY");

        // Empty input should be mapped to the supplied empty value
        assertEquals("EMPTY", withEmpty.convert(""));

        // Non‑empty input should be delegated
        assertEquals("FOO", withEmpty.convert("foo"));
        Mockito.verify(delegate, Mockito.times(1)).convert("foo");
        Mockito.verifyNoMoreInteractions(delegate);

        // ----- Scenario 2: null empty value -----
        // When the empty value is null the original delegate must be returned unchanged
        Converter<String> same = Converters.newEmptyValueConverter(delegate, null);
        assertSame("When emptyValue is null the delegate should be returned unchanged", delegate, same);
    }
}
