package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.MapConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_11_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a configuration source that mimics a map of collections:
        //   my.map.key1[0]=v1
        //   my.map.key1[1]=v2
        //   my.map.key2[0]=v3
        Map<String, String> data = Map.of(
                "my.map.key1[0]", "v1",
                "my.map.key1[1]", "v2",
                "my.map.key2[0]", "v3"
        );
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("test", data, 100))
                .build();

        // 1️⃣ Use an ArrayList factory – we expect ordered lists per key.
        IntFunction<ArrayList<String>> listFactory = size -> new ArrayList<>(size);
        Map<String, ArrayList<String>> resultList = config.getValues("my.map", String.class, String.class, listFactory);

        assertNotNull(resultList);
        assertEquals(2, resultList.size());
        assertTrue(resultList.containsKey("key1"));
        assertTrue(resultList.containsKey("key2"));

        List<String> key1Values = resultList.get("key1");
        assertEquals(2, key1Values.size());
        assertEquals("v1", key1Values.get(0));
        assertEquals("v2", key1Values.get(1));

        List<String> key2Values = resultList.get("key2");
        assertEquals(1, key2Values.size());
        assertEquals("v3", key2Values.get(0));

        // 2️⃣ Use a LinkedHashSet factory – we expect a set (no duplicates) preserving insertion order.
        IntFunction<LinkedHashSet<String>> setFactory = size -> new LinkedHashSet<>(size);
        Map<String, LinkedHashSet<String>> resultSet = config.getValues("my.map", String.class, String.class, setFactory);

        assertNotNull(resultSet);
        assertEquals(2, resultSet.size());
        assertTrue(resultSet.containsKey("key1"));
        assertTrue(resultSet.containsKey("key2"));

        Set<String> key1Set = resultSet.get("key1");
        assertEquals(2, key1Set.size());
        // LinkedHashSet preserves order, so iterator should yield v1 then v2
        assertArrayEquals(new String[]{"v1", "v2"}, key1Set.toArray());

        Set<String> key2Set = resultSet.get("key2");
        assertEquals(1, key2Set.size());
        assertTrue(key2Set.contains("v3"));
    }
}
