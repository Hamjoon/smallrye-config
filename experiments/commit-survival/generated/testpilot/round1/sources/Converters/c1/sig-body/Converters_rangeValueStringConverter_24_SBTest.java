package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_rangeValueStringConverter_24_SBTest {

    @Test
    public void testRangeValueStringConverter() {
        // ----- Arrange -------------------------------------------------------
        // Mock a delegate Converter<Integer>
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // The delegate should convert any numeric string to its Integer value
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Create a range converter with min = 10 (inclusive) and max = 20 (exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate,
                "10",   // minimumValue
                true,   // minInclusive
                "20",   // maximumValue
                false   // maxInclusive
        );

        // ----- Act & Assert ---------------------------------------------------
        // 1. Value inside the range should be converted correctly
        Integer inside = rangeConverter.convert("15");
        assertThat(inside, is(15));
        // Verify that the delegate was used for the conversion
        Mockito.verify(delegate).convert("15");

        // 2. Value equal to the minimum (inclusive) should be accepted
        Integer atMin = rangeConverter.convert("10");
        assertThat(atMin, is(10));
        Mockito.verify(delegate).convert("10");

        // 3. Value equal to the maximum (exclusive) should be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should contain the configured bounds
            String expectedMsg = ConfigMessages.msg.rangeValue("Integer", "10", true, "20", false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // 4. Value below the minimum should be rejected
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.rangeValue("Integer", "10", true, "20", false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // 5. Value above the maximum should be rejected
        try {
            rangeConverter.convert("25");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.rangeValue("Integer", "10", true, "20", false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // Verify that the delegate was called for each conversion attempt
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("20");
        Mockito.verify(delegate).convert("25");
    }
}
