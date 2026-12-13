package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.MapConfigSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_11_SBTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1) Build a config that contains an indexed map of collections:
        //    my.map.key1[0]=1
        //    my.map.key1[1]=2
        //    my.map.key2[0]=3
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1[0]", "1");
        props.put("my.map.key1[1]", "2");
        props.put("my.map.key2[0]", "3");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(props, "test"))
                .build();

        // -----------------------------------------------------------------
        // 2) Retrieve the map of collections using getValues(...)
        // -----------------------------------------------------------------
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>(size);
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);

        Map<String, List<Integer>> result = config.getValues(
                "my.map",
                Converters.STRING_CONVERTER,
                Converters.INTEGER_CONVERTER,
                mapFactory,
                collectionFactory);

        // -----------------------------------------------------------------
        // 3) Verify the content of the returned map
        // -----------------------------------------------------------------
        assertEquals("Map should contain exactly 2 keys", 2, result.size());

        List<Integer> key1Values = result.get("key1");
        assertNotNull("Values for key1 must not be null", key1Values);
        assertEquals("key1 should have 2 elements", 2, key1Values.size());
        assertEquals(Integer.valueOf(1), key1Values.get(0));
        assertEquals(Integer.valueOf(2), key1Values.get(1));

        List<Integer> key2Values = result.get("key2");
        assertNotNull("Values for key2 must not be null", key2Values);
        assertEquals("key2 should have 1 element", 1, key2Values.size());
        assertEquals(Integer.valueOf(3), key2Values.get(0));

        // -----------------------------------------------------------------
        // 4) Verify that a missing top‑level property triggers NoSuchElementException
        // -----------------------------------------------------------------
        try {
            config.getValues(
                    "non.existing",
                    Converters.STRING_CONVERTER,
                    Converters.INTEGER_CONVERTER,
                    mapFactory,
                    collectionFactory);
            fail("Expected NoSuchElementException for a missing property");
        } catch (NoSuchElementException expected) {
            // expected – message should contain the property name
            assertTrue(expected.getMessage().contains("non.existing"));
        }
    }
}
