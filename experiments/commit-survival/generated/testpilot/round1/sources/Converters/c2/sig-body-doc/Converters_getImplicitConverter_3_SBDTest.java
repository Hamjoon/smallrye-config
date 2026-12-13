package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SBDTest {

    // A simple type that has no implicit converter in SmallRye Config
    static class Dummy {
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Known implicit conversion (Integer) -----
        Converter<Integer> intConverter = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should be present", intConverter);
        // Verify that the converter actually converts a String to the expected Integer value
        assertEquals(Integer.valueOf(123), intConverter.convert("123"));

        // ----- Unknown implicit conversion (Dummy) -----
        Converter<Dummy> dummyConverter = Converters.getImplicitConverter(Dummy.class);
        assertNull("Implicit converter for an unknown type should be null", dummyConverter);
    }
}
