package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class KeyMap_toString_35_SBUTest {

    @Test
    public void testToString() throws Exception {
        // root map
        KeyMap<String> root = new KeyMap<>();
        setField(root, "rootValue", "root");

        // child entry
        KeyMap<String> child = new KeyMap<>();
        setField(child, "rootValue", "child");
        getChildrenMap(root).put("child", child);

        // any entry
        KeyMap<String> any = new KeyMap<>();
        setField(any, "rootValue", "any");
        setField(root, "any", any);

        // build the string representation
        StringBuilder sb = new StringBuilder();
        root.toString(sb);
        String result = sb.toString();

        String expected = "KeyMap(value=root) {child=>KeyMap(value=child) {},(any)=>KeyMap(value=any) {}}";
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------------
    // Reflection helpers – they allow us to set the private fields used by
    // KeyMap#toString without relying on any public API that might change.
    // -----------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, KeyMap<String>> getChildrenMap(KeyMap<String> map) throws Exception {
        // The internal map that backs entrySet() is called “children” in the
        // current SmallRye Config implementation.  If the name changes we try a
        // couple of fall‑backs before giving up.
        String[] possibleNames = {"children", "map", "entries"};
        for (String name : possibleNames) {
            try {
                Field f = findField(map.getClass(), name);
                f.setAccessible(true);
                Object o = f.get(map);
                if (o instanceof Map) {
                    return (Map<String, KeyMap<String>>) o;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next candidate name
            }
        }
        throw new IllegalStateException("Unable to locate the children map field in KeyMap");
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
