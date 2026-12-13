package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_isOptionalConverter_28_STest {

    @Test
    public void testIsOptionalConverter() {
        // A regular converter (String -> Integer) should NOT be considered optional
        Converter<Integer> intConverter = Integer::valueOf;
        assertFalse("Regular converters must not be reported as optional",
                Converters.isOptionalConverter(intConverter));

        // An optional converter created via Converters.optional(...) SHOULD be reported as optional
        Converter<Optional<String>> optionalConverter = Converters.optional(String.class);
        assertTrue("Optional converters must be reported as optional",
                Converters.isOptionalConverter(optionalConverter));
    }
}
