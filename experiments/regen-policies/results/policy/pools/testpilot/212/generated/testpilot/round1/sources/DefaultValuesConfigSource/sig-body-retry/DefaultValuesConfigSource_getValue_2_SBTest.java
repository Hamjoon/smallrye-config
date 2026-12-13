package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class DefaultValuesConfigSource_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // ----- set‑up normal properties -----
        Map<String, String> properties = new HashMap<>();
        properties.put("my.prop", "value1");

        // ----- set‑up wildcard properties -----
        // The constructor of DefaultValuesConfigSource expects a Map<String,String> for wildcards,
        // where the key is the wildcard pattern (e.g., "my.*").
        Map<String, String> wildcards = new HashMap<>();
        wildcards.put("my.*", "wildcardValue");

        // ----- instance with hasProfiledName = false -----
        DefaultValuesConfigSource source = new DefaultValuesConfigSource(properties, wildcards, false);

        // 1. direct property lookup
        assertEquals("value1", source.getValue("my.prop"));

        // 2. wildcard property lookup (not present in the direct map)
        assertEquals("wildcardValue", source.getValue("my.other"));

        // 3. profiled name – should be filtered out because hasProfiledName is false
        assertNull(source.getValue("%my.prop"));
    }
}
