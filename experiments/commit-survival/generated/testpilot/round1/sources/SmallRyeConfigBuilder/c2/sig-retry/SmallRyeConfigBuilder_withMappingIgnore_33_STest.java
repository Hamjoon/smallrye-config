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
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String ignorePath = "my.ignore.path";

        // Act
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(ignorePath);

        // Assert – the method must be fluent
        assertSame("withMappingIgnore should return the same builder instance", builder, returned);

        // Assert – the ignore path must be stored inside the builder.
        // The internal field name is not part of the public API, therefore we locate it via reflection.
        boolean found = false;
        for (Field f : getAllDeclaredFields(builder.getClass())) {
            // The builder stores the ignore paths in a Collection (normally a Set) of Strings.
            if (Collection.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Collection<String> coll = (Collection<String>) f.get(builder);
                if (coll != null && coll.contains(ignorePath)) {
                    found = true;
                    break;
                }
            }
        }
        assertTrue("The ignore path should be stored in a Collection<String> field of the builder", found);
    }

    /**
     * Returns all declared fields of the given class and its super‑classes (excluding {@code Object}).
     */
    private static Field[] getAllDeclaredFields(Class<?> clazz) {
        // Walk the class hierarchy, collecting fields.
        java.util.List<Field> fields = new java.util.ArrayList<>();
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Field f : current.getDeclaredFields()) {
                fields.add(f);
            }
            current = current.getSuperclass();
        }
        return fields.toArray(new Field[0]);
    }
}
