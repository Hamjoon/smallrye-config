package io.smallrye.config;

import io.smallrye.config.ImplicitConverters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitConverters_getConverter_1_STest {

    // Simple enum used for testing the enum conversion path
    private enum SampleEnum {
        ONE,
        TWO,
        THREE
    }

    @Test
    public void testGetConverter() {
        // ----- Integer conversion -----
        Converter<Integer> intConverter = ImplicitConverters.getConverter(Integer.class);
        assertNotNull("Converter for Integer should not be null", intConverter);
        Integer intResult = intConverter.convert("123");
        assertEquals("Integer conversion failed", Integer.valueOf(123), intResult);

        // ----- Primitive int conversion (should reuse the same logic) -----
        Converter<Integer> intPrimConverter = ImplicitConverters.getConverter(int.class);
        assertNotNull("Converter for primitive int should not be null", intPrimConverter);
        Integer intPrimResult = intPrimConverter.convert("456");
        assertEquals("Primitive int conversion failed", Integer.valueOf(456), intPrimResult);

        // ----- Enum conversion -----
        @SuppressWarnings("unchecked")
        Converter<SampleEnum> enumConverter = (Converter<SampleEnum>) ImplicitConverters.getConverter(SampleEnum.class);
        assertNotNull("Converter for SampleEnum should not be null", enumConverter);
        SampleEnum enumResult = enumConverter.convert("TWO");
        assertEquals("Enum conversion failed", SampleEnum.TWO, enumResult);

        // ----- Unsupported type conversion -----
        Converter<Object> objectConverter = ImplicitConverters.getConverter(Object.class);
        assertNull("Converter for an unsupported type (Object) should be null", objectConverter);
    }
}
