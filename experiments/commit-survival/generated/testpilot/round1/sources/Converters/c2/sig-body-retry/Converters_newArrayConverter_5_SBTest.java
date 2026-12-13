package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * Tests for {@link Converters#newArrayConverter(Converter, Class)}.
 */
public class Converters_newArrayConverter_5_SBTest {

    @Test
    public void testNewArrayConverter() {
        // -------------------------------------------------
        // 1) Successful creation for a real array type
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = Mockito.mock(Converter.class);
        // The mock simply prefixes the input so we can recognise it later
        Mockito.when(itemConverter.convert(anyString()))
               .thenAnswer((Answer<String>) inv -> "converted:" + inv.getArgument(0));

        // Create an array converter for String[]
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        assertNotNull("Array converter must not be null", arrayConverter);

        // Convert a comma‑separated string
        String[] result = arrayConverter.convert("one,two,three");
        assertNotNull("Resulting array must not be null", result);
        assertThat("Array length must be 3", result.length, Matchers.is(3));
        assertThat(result[0], Matchers.is("converted:one"));
        assertThat(result[1], Matchers.is("converted:two"));
        assertThat(result[2], Matchers.is("converted:three"));

        // -------------------------------------------------
        // 2) Illegal argument when the supplied type is not an array
        // -------------------------------------------------
        try {
            Converters.newArrayConverter(itemConverter, String.class);
            fail("Expected an exception because the supplied type is not an array");
        } catch (RuntimeException e) {
            // The exact exception type is a ConfigException produced by ConfigMessages,
            // but we only need to verify that an exception is thrown and its message mentions the type.
            String expectedFragment = String.class.getName();
            assertThat("Exception message should contain the non‑array type name",
                       e.getMessage(), Matchers.containsString(expectedFragment));
        }
    }
}
