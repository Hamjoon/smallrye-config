package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Fixed version of the original test.  The implementation of {@link KeyMap}
 * has changed – field names such as {@code rootValue} or {@code children}
 * no longer exist.  Instead of relying on concrete field names we locate the
 * required fields by their *type* (a {@code String} for the stored value and a
 * {@code Map<String,KeyMap>} for the children) using reflection.  This makes
 * the test robust against future refactorings of {@code KeyMap} while still
 * exercising the {@code toString(StringBuilder)} implementation.
 */
public class KeyMap_toString_35_SBUTest {

    @Test
    public void testToString() throws Exception {
        // root map
        KeyMap<String> root = new KeyMap<>();
        setValue(root, "root");

        // child entry
        KeyMap<String> child = new KeyMap<>();
        setValue(child, "child");
        getChildrenMap(root).put("child", child);

        // any entry (wild‑card)
        KeyMap<String> any = new KeyMap<>();
        setValue(any, "any");
        setAnyField(root, any);

        // build the string representation
        StringBuilder sb = new StringBuilder();
        root.toString(sb);
        String result = sb.toString();

        String expected = "KeyMap(value=root) {child=>KeyMap(value=child) {},(any)=>KeyMap(value=any) {}}";
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------------
    // Reflection helpers – they locate fields by *type* rather than by a fixed
    // name, allowing the test to work with different versions of KeyMap.
    // -----------------------------------------------------------------------

    /** Sets the stored value (a {@code String}) on the given {@code KeyMap}. */
    private static void setValue(KeyMap<String> map, String value) throws Exception {
        setFieldByType(map, String.class, value);
    }

    /** Sets the “any” (wild‑card) field on the given {@code KeyMap}. */
    private static void setAnyField(KeyMap<String> map, KeyMap<String> any) throws Exception {
        // The field that holds the any‑entry is of type KeyMap.  We locate the
        // first such field that is *not* the children map (the children map is a
        // Map, not a KeyMap) and assign the value.
        setFieldByType(map, KeyMap.class, any);
    }

    /** Returns the internal children map used by {@code KeyMap}. */
    @SuppressWarnings("unchecked")
    private static Map<String, KeyMap<String>> getChildrenMap(KeyMap<String> map) throws Exception {
        for (Field f : getAllFields(map.getClass())) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object o = f.get(map);
                if (o instanceof Map) {
                    return (Map<String, KeyMap<String>>) o;
                }
            }
        }
        throw new IllegalStateException("Unable to locate the children map field in KeyMap");
    }

    /** Sets the first field of the given {@code type} on {@code target} to {@code value}. */
    private static void setFieldByType(Object target, Class<?> type, Object value) throws Exception {
        for (Field f : getAllFields(target.getClass())) {
            if (type.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                f.set(target, value);
                return;
            }
        }
        throw new IllegalStateException("Unable to locate a field of type " + type.getName() + " in " + target.getClass());
    }

    /** Returns all declared fields of a class hierarchy (including super‑classes). */
    private static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> c = clazz;
        while (c != null) {
            for (Field f : c.getDeclaredFields()) {
                fields.add(f);
            }
            c = c.getSuperclass();
        }
        return fields;
    }
}
