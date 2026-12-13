package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Constructor;

public class DefaultValuesConfigSource_getValue_2_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // direct property
        Map<String, String> properties = new HashMap<>();
        properties.put("my.prop", "direct");

        // wildcard property (e.g. my.* -> wild)
        Map<PropertyName, String> wildcards = new HashMap<>();
        wildcards.put(new PropertyName("my.*"), "wild");

        // DefaultValuesConfigSource does not have a public constructor that takes the maps,
        // so we obtain the (Map, Map) constructor via reflection.
        Constructor<DefaultValuesConfigSource> ctor = DefaultValuesConfigSource.class
                .getDeclaredConstructor(Map.class, Map.class);
        ctor.setAccessible(true);
        DefaultValuesConfigSource source = ctor.newInstance(properties, wildcards);

        // exact match should win over wildcard
        assertEquals("direct", source.getValue("my.prop"));

        // no exact match – wildcard should be applied
        assertEquals("wild", source.getValue("my.other"));

        // no match at all – should return null
        assertNull(source.getValue("unknown"));
    }
}
