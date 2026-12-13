package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Converters_getImplicitConverter_3_STest {

    // Simple enum for testing enum conversion
    enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Integer conversion -----
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConv);
        assertEquals("Integer conversion failed", Integer.valueOf(42), intConv.convert("42"));

        // ----- Boolean conversion -----
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Converter for Boolean should not be null", boolConv);
        assertEquals("Boolean conversion failed (true)", Boolean.TRUE, boolConv.convert("true"));
        assertEquals("Boolean conversion failed (false)", Boolean.FALSE, boolConv.convert("false"));

        // ----- Enum conversion -----
        Converter<SampleEnum> enumConv = Converters.getImplicitConverter(SampleEnum.class);
        assertNotNull("Converter for SampleEnum should not be null", enumConv);
        assertEquals("Enum conversion failed", SampleEnum.ONE, enumConv.convert("ONE"));
        assertEquals("Enum conversion failed (case‑insensitive)", SampleEnum.TWO, enumConv.convert("two"));

        // ----- Unsupported type (Date) -----
        Converter<Date> dateConv = Converters.getImplicitConverter(Date.class);
        assertNull("Converter for unsupported type Date should be null", dateConv);
    }
}
