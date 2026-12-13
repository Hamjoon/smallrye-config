package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingNames_36_STest {

    @Test
    public void testWithMappingNames() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a nested mapping structure that will be passed to the
        //    builder.  The exact shape matches the signature of
        //    SmallRyeConfigBuilder.withMappingNames(...).
        // -----------------------------------------------------------------
        Set<String> altNames = new HashSet<>();
        altNames.add("my.prop.alt1");
        altNames.add("my.prop.alt2");

        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", altNames);

        Map<String, Map<String, Set<String>>> mappingNames = new HashMap<>();
        mappingNames.put("com.example.Foo", inner);

        // -----------------------------------------------------------------
        // 2. Create the builder and apply the mapping names.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMappingNames(mappingNames);

        // -----------------------------------------------------------------
        // 3. Verify the fluent‑API contract – the same instance must be
        //    returned.
        // -----------------------------------------------------------------
        assertSame("withMappingNames should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // 4. Retrieve the stored mapping names.
        //    The implementation may expose them via a public getter or keep them
        //    in a private field called “mappingNames”.  We first try the public
        //    getter; if it does not exist we fall back to reflection.
        // -----------------------------------------------------------------
        Map<String, Map<String, Set<String>>> stored = null;

        // 4a – try a public getter (the API provides one in recent versions)
        try {
            stored = (Map<String, Map<String, Set<String>>>) builder.getClass()
                    .getMethod("getMappingNames")
                    .invoke(builder);
        } catch (NoSuchMethodException ignored) {
            // 4b – no public getter – look for a private field named “mappingNames”
            Field field = null;
            try {
                field = builder.getClass().getDeclaredField("mappingNames");
            } catch (NoSuchFieldException e) {
                // As a safety‑net, search any Map‑typed field that contains the word
                // “mapping” (the original test’s intent).
                for (Field f : builder.getClass().getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(f.getType())
                            && f.getName().toLowerCase().contains("mapping")) {
                        field = f;
                        break;
                    }
                }
            }
            assertNotNull("The builder should contain a private field holding the supplied mapping names", field);
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Map<String, Set<String>>> value = (Map<String, Map<String, Set<String>>>) field.get(builder);
            stored = value;
        }

        // -----------------------------------------------------------------
        // 5. Finally, assert that the stored map matches the one we supplied.
        // -----------------------------------------------------------------
        assertNotNull("Stored mapping names must not be null", stored);
        assertEquals("Stored mapping names must match the supplied map", mappingNames, stored);
    }
}
