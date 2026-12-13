package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_getConverterInstance_4_STest {

    // Simple converter used for the test
    public static class UpperCaseConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value == null ? null : value.toUpperCase();
        }
    }

    @Test
    public void testGetConverterInstance() {
        // Build a minimal ConfigMappingContext – the default builder creates a context
        // with an empty configuration which is sufficient for this test.
        ConfigMappingContext context = ConfigMappingContext.builder().build();

        // Obtain a converter instance for the UpperCaseConverter class
        Converter<String> converter = context.getConverterInstance(UpperCaseConverter.class);

        // Verify that the returned instance is not null and of the expected type
        assertNotNull("Converter instance should not be null", converter);
        assertTrue("Converter should be an instance of UpperCaseConverter",
                converter instanceof UpperCaseConverter);

        // Verify the conversion logic works as expected
        String input = "hello world";
        String expected = "HELLO WORLD";
        assertEquals("Converter should transform the input to upper case", expected, converter.convert(input));
    }
}
