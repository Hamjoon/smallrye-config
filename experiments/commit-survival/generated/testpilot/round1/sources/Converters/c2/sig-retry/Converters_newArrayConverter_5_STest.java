package io.smallrye.config;

import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newArrayConverter(Converter, Class)}.
 */
public class Converters_newArrayConverter_5_STest {

    @Test
    public void testNewArrayConverter() {
        // Arrange – a mock item converter that simply returns the same string it receives
        @SuppressWarnings("unchecked")
        Converter<String> itemConverter = Mockito.mock(Converter.class);
        Mockito.when(itemConverter.convert(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – create an array converter for String[] and convert a CSV string
        // The second argument must be the component type (String.class), not the array type.
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String.class);
        String input = "alpha,beta,gamma";
        String[] result = arrayConverter.convert(input);

        // Assert – the result is a String[] with the expected values
        assertNotNull("Resulting array should not be null", result);
        assertThat("Array length should match number of items", result.length, is(3));
        assertArrayEquals("Array contents should be split correctly",
                new String[] { "alpha", "beta", "gamma" }, result);

        // Verify that the item converter was invoked exactly once for each element
        Mockito.verify(itemConverter, Mockito.times(1)).convert("alpha");
        Mockito.verify(itemConverter, Mockito.times(1)).convert("beta");
        Mockito.verify(itemConverter, Mockito.times(1)).convert("gamma");
        Mockito.verifyNoMoreInteractions(itemConverter);
    }
}
