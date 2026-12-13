package io.smallrye.config;

import io.smallrye.config.Converter; // corrected import
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_21_SBTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- common test data -------------------------------------------------
        Comparator<Integer> intComparator = Integer::compare;
        Converter<Integer> intDelegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        // -------------------------------------------------------------------------

        // ---- inclusive = true ----------------------------------------------------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                intComparator,
                intDelegate,
                "10",          // maximum value as String
                true);        // inclusive

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value equal to the maximum is accepted because inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // value above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (inclusive=true)");
        } catch (IllegalArgumentException expected) {
            // expected – message is not asserted, only the type
        }

        // ---- inclusive = false ---------------------------------------------------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                intComparator,
                intDelegate,
                "10",          // maximum value as String
                false);       // exclusive

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // value equal to the maximum must cause an IllegalArgumentException because exclusive = false
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value == maximum (inclusive=false)");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // value above the maximum must also cause an IllegalArgumentException
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (inclusive=false)");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
