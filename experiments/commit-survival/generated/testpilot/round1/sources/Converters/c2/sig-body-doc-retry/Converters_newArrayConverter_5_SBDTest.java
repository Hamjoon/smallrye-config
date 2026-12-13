package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newArrayConverter_5_SBDTest {

    @Test
    public void testNewArrayConverter() {
        // -----------------------------------------------------------------
        // 1) Verify that a non‑array class causes the expected exception
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> dummyItemConverter = mock(Converter.class);
        try {
            Converters.newArrayConverter(dummyItemConverter, String.class);
            fail("Expected IllegalArgumentException for non‑array type");
        } catch (IllegalArgumentException e) {
            // the message comes from ConfigMessages.msg.notArrayType(...)
            assertTrue(e.getMessage().contains("String"));
        }

        // -----------------------------------------------------------------
        // 2) Verify correct conversion for a valid array type
        // -----------------------------------------------------------------
        // Mock an item converter that simply parses integers
        @SuppressWarnings("unchecked")
        Converter<Integer> intItemConverter = mock(Converter.class);
        when(intItemConverter.convert(anyString())).thenAnswer(invocation -> {
            String s = invocation.getArgument(0);
            return Integer.valueOf(s.trim());
        });

        // Obtain an array converter for int[]
        Converter<int[]> arrayConverter = Converters.newArrayConverter(intItemConverter, int[].class);
        assertNotNull("Array converter must not be null", arrayConverter);

        // Convert a comma‑separated string
        int[] result = arrayConverter.convert("10, 20,30");
        assertNotNull("Resulting array must not be null", result);
        assertArrayEquals("Array contents must match converted items", new int[]{10, 20, 30}, result);

        // Verify that the item converter was invoked exactly three times with the expected values
        verify(intItemConverter, times(1)).convert("10");
        verify(intItemConverter, times(1)).convert("20");
        verify(intItemConverter, times(1)).convert("30");
        verifyNoMoreInteractions(intItemConverter);
    }
}
