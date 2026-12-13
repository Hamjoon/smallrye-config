package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Converters_getImplicitConverter_3_SBTest {

    // a simple user‑defined type that has no implicit converter
    static class Dummy {}

    /**
     * Helper that invokes the {@code convert(String)} method on a converter instance.
     *
     * @param converter the converter object returned by {@link Converters#getImplicitConverter(Class)}
     * @param value     the string value to convert
     * @return the converted object
     */
    private static Object invokeConvert(Object converter, String value) {
        try {
            Method m = converter.getClass().getMethod("convert", String.class);
            return m.invoke(converter, value);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Failed to invoke convert method on converter", e);
        }
    }

    @Test
    public void testGetImplicitConverter() {
        // ----- Integer -----
        Object intConv = Converters.getImplicitConverter(Integer.class);
        assertNotNull("Implicit converter for Integer should not be null", intConv);
        assertEquals("Converter should parse integer strings correctly",
                Integer.valueOf(123), invokeConvert(intConv, "123"));

        // ----- Boolean -----
        Object boolConv = Converters.getImplicitConverter(Boolean.class);
        assertNotNull("Implicit converter for Boolean should not be null", boolConv);
        assertEquals("Converter should parse true string correctly",
                Boolean.TRUE, invokeConvert(boolConv, "true"));
        assertEquals("Converter should parse false string correctly",
                Boolean.FALSE, invokeConvert(boolConv, "false"));

        // ----- Unsupported type (Dummy) -----
        Object dummyConv = Converters.getImplicitConverter(Dummy.class);
        assertNull("Implicit converter for an unsupported type should be null", dummyConv);
    }
}
