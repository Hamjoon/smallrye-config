package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#isOptionalConverter(Converter)}.
 */
public class Converters_isOptionalConverter_28_SBTest {

    @Test
    public void testIsOptionalConverter() {
        // 1. Converters that are known optional converters
        assertTrue("OPTIONAL_INT_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_INT_CONVERTER));
        assertTrue("OPTIONAL_LONG_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_LONG_CONVERTER));
        assertTrue("OPTIONAL_DOUBLE_CONVERTER should be recognised as optional",
                Converters.isOptionalConverter(Converters.OPTIONAL_DOUBLE_CONVERTER));

        // 2. An instance of the internal OptionalConverter wrapper
        @SuppressWarnings("unchecked")
        Converter<String> dummyStringConverter = Mockito.mock(Converter.class);
        Converters.OptionalConverter<String> optionalWrapper = new Converters.OptionalConverter<>(dummyStringConverter);
        assertTrue("OptionalConverter wrapper should be recognised as optional",
                Converters.isOptionalConverter(optionalWrapper));

        // 3. A regular converter that is NOT optional
        @SuppressWarnings("unchecked")
        Converter<Integer> regularConverter = Mockito.mock(Converter.class);
        assertFalse("A regular converter should NOT be recognised as optional",
                Converters.isOptionalConverter(regularConverter));
    }
}
