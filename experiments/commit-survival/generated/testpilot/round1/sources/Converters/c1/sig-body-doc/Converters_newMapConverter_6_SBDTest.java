package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.function.IntFunction;

/**
 * Tests for {@link Converters#newMapConverter(Converters.Converter, Converters.Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_SBDTest {

    @Test
    public void testNewMapConverter() {
        // ----- arrange -------------------------------------------------------
        // key converter – identity (String → String)
        Converters.Converter<String> keyConverter = (String s) -> s;

        // value converter – parses an integer (String → Integer)
        Converters.Converter<Integer> valueConverter = (String s) -> Integer.valueOf(s);

        // map factory – creates a HashMap sized to the expected number of entries
        IntFunction<Map<String, Integer>> mapFactory = (int size) -> new HashMap<>(size);

        // obtain the map converter under test
        Converters.Converter<Map<String, Integer>> mapConverter =
                Converters.newMapConverter(keyConverter, valueConverter, mapFactory);

        // ----- act -----------------------------------------------------------
        String source = "foo=10;bar=20";
        Map<String, Integer> result = mapConverter.convert(source);

        // ----- assert --------------------------------------------------------
        assertNotNull("Converter should not be null", mapConverter);
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Value for key 'foo' is incorrect", Integer.valueOf(10), result.get("foo"));
        assertEquals("Value for key 'bar' is incorrect", Integer.valueOf(20), result.get("bar"));

        // also verify that the supplied mapFactory was used (by checking the concrete type)
        assertTrue("Map should be a HashMap as created by the factory",
                result instanceof HashMap);
    }
}
