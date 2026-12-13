package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_STest {

    private enum TestEnum {
        VALUE1,
        VALUE2
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Integer conversion -----
        Converter<Integer> intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConv);
        assertEquals("Converter should parse string to Integer", Integer.valueOf(42), intConv.convert("42"));

        // ----- Boolean conversion -----
        Converter<Boolean> boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConv);
        assertTrue("Converter should parse \"true\" to Boolean true", boolConv.convert("true"));
        assertFalse("Converter should parse \"false\" to Boolean false", boolConv.convert("false"));

        // ----- Enum conversion -----
        Converter<TestEnum> enumConv = Converters.getImplicitConverter(TestEnum.class);
        assertNotNull("Implicit converter for TestEnum should not be null", enumConv);
        assertEquals("Converter should map string to enum constant", TestEnum.VALUE2, enumConv.convert("VALUE2"));

        // ----- Unsupported type (Date) -----
        Converter<Date> dateConv = Converters.getImplicitConverter(Date.class);
        assertNull("Implicit converter for java.util.Date should be null (unsupported)", dateConv);
    }
}
