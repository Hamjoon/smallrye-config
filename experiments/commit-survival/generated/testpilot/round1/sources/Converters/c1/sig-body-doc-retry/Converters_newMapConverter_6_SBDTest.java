package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converters#newMapConverter(Converter, Converter, IntFunction)}.
 */
public class Converters_newMapConverter_6_SBDTest {

    @Test
    public void testNewMapConverter() {
        // ----- arrange -------------------------------------------------------
        // key converter – identity (String → String)
        Converter<String> keyConverter = s -> s;

        // value converter – parses an integer (String → Integer)
        Converter<Integer> valueConverter = s -> Integer.valueOf(s);

        // map factory – creates a HashMap sized to the expected number of entries
        IntFunction<Map<String, Integer>> mapFactory = size -> new HashMap<>(size);

        // obtain the map converter under test
        Converter<Map<String, Integer>> mapConverter =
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
