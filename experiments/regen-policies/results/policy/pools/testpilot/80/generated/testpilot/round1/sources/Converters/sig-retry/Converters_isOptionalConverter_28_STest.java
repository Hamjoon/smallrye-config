package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_isOptionalConverter_28_STest {

    @Test
    public void testIsOptionalConverter() {
        // A regular (non‑optional) converter
        Converter<String> stringConverter = s -> s;
        assertFalse("A plain converter must not be recognised as optional",
                Converters.isOptionalConverter(stringConverter));

        // Wrap the plain converter with the optional converter provided by Converters
        Converter<Optional<String>> optionalConverter = Converters.optionalConverter(stringConverter);
        assertTrue("The optional wrapper must be recognised as an optional converter",
                Converters.isOptionalConverter(optionalConverter));
    }
}
