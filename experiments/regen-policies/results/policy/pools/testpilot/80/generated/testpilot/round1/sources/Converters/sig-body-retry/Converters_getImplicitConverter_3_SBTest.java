package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SBTest {

    // Simple enum used to verify enum conversion
    private enum MyEnum {
        ONE, TWO
    }

    // Class without any implicit converter
    private static class NoConverter {
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Integer conversion -----
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Integer converter should not be null", intConv);
        assertEquals("Integer conversion failed", Integer.valueOf(123), intConv.convert("123"));

        // ----- Boolean conversion -----
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Boolean converter should not be null", boolConv);
        assertEquals("Boolean conversion failed (true)", Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Boolean conversion failed (false)", Boolean.FALSE, boolConv.convert("false"));

        // ----- Enum conversion -----
        Converter<MyEnum> enumConv = Converters.getImplicitConverter(MyEnum.class);
        assertNotNull("Enum converter should not be null", enumConv);
        assertEquals("Enum conversion failed", MyEnum.TWO, enumConv.convert("TWO"));

        // ----- No implicit converter case -----
        Converter<NoConverter> noConv = Converters.getImplicitConverter(NoConverter.class);
        assertNull("Converter for a type without implicit support should be null", noConv);
    }
}
