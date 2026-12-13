package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingIgnore_33_STest {

    @Test
    public void testWithMappingIgnore() throws Exception {
        // Arrange: create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Act: add a mapping‑ignore entry
        String ignoredPath = "my.ignore.path";
        builder.withMappingIgnore(ignoredPath);

        // Assert: locate the internal collection that stores ignored paths.
        // The exact field name may vary between SmallRye Config versions, so we search
        // for any Set/Collection field that contains the added path.
        Field[] fields = SmallRyeConfigBuilder.class.getDeclaredFields();
        boolean found = false;

        for (Field field : fields) {
            // Look for a Set or Collection field (the internal storage is a Set<String>)
            if (Set.class.isAssignableFrom(field.getType()) ||
                Collection.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                Collection<String> collection = (Collection<String>) field.get(builder);
                if (collection != null && collection.contains(ignoredPath)) {
                    found = true;
                    break;
                }
            }
        }

        assertTrue("The builder should contain the ignored path in one of its internal collections", found);
    }
}
