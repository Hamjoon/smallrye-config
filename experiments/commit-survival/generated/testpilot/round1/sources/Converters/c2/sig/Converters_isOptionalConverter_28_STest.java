package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_isOptionalConverter_28_STest {

    @Test
    public void testIsOptionalConverter() {
        // A simple non‑optional converter (String → Integer)
        Converter<Integer> intConverter = Integer::valueOf;

        // Wrap it with Converters.optional to obtain an Optional‑converter
        Converter<Optional<Integer>> optionalIntConverter = Converters.optional(intConverter);

        // The optional wrapper must be recognised as an optional converter
        assertTrue("The optional converter should be identified as optional",
                Converters.isOptionalConverter(optionalIntConverter));

        // The original plain converter must NOT be identified as optional
        assertFalse("A plain converter should not be identified as optional",
                Converters.isOptionalConverter(intConverter));

        // Additionally, verify that a completely unrelated mock converter is not optional
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = (Converter<String>) org.mockito.Mockito.mock(Converter.class);
        assertFalse("A mock converter should not be identified as optional",
                Converters.isOptionalConverter(mockConverter));
    }
}
