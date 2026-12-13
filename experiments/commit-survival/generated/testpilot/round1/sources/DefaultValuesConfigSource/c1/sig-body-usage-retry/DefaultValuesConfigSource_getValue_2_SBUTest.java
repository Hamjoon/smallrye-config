package io.smallrye.config;

import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultValuesConfigSource_getValue_2_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // 1️⃣ Prepare a properties map with a concrete entry
        Map<String, String> properties = new HashMap<>();
        properties.put("simple.key", "simpleValue");

        // 2️⃣ Prepare a wildcards map – the key is a PropertyName that will match the lookup name
        Map<PropertyName, String> wildcards = new HashMap<>();
        PropertyName wildcardKey = new PropertyName("wildcard.key");
        wildcards.put(wildcardKey, "wildcardValue");

        // 3️⃣ Instantiate DefaultValuesConfigSource using the (package‑private) constructor that
        //    accepts the two maps. Because the test lives in the same package we could call it
        //    directly, but using reflection makes the test robust even if the constructor
        //    visibility changes in the future.
        Constructor<DefaultValuesConfigSource> ctor = DefaultValuesConfigSource.class
                .getDeclaredConstructor(Map.class, Map.class);
        ctor.setAccessible(true);
        DefaultValuesConfigSource source = ctor.newInstance(properties, wildcards);

        // 4️⃣ Verify lookup behaviour

        // a) Value found in the properties map
        assertEquals("simpleValue", source.getValue("simple.key"));

        // b) Value not in properties but present in the wildcards map
        assertEquals("wildcardValue", source.getValue("wildcard.key"));

        // c) Value absent from both maps should return null
        assertNull(source.getValue("non.existent"));
    }
}
