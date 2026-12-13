package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_writeReplace_5_STest {

    @Test
    public void testWriteReplace() throws Exception {
        // Prepare a deterministic environment map
        Map<String, String> testEnv = new HashMap<>();
        testEnv.put("TEST_KEY", "testValue");
        testEnv.put("ANOTHER_KEY", "anotherValue");

        // Create a real EnvConfigSource instance (it will read the real process env)
        EnvConfigSource source = new EnvConfigSource();

        // The fields we need to modify are declared in the superclass (AbstractConfigSource)
        Class<?> superClass = EnvConfigSource.class.getSuperclass();

        // Replace its internal properties map with our test map via reflection
        Field propsField = superClass.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(source, Collections.unmodifiableMap(testEnv));

        // Also set a deterministic name and ordinal (they are final in the superclass,
        // but we can still modify them via reflection for the purpose of the test)
        Field nameField = superClass.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "test-env-source");

        Field ordinalField = superClass.getDeclaredField("ordinal");
        ordinalField.setAccessible(true);
        ordinalField.setInt(source, 123);

        // Invoke writeReplace()
        Object replacement = source.writeReplace();

        // The replacement must be the private static SerializedForm inner class
        Class<?> serializedFormClass = Class.forName("io.smallrye.config.EnvConfigSource$SerializedForm");
        assertEquals("writeReplace should return a SerializedForm instance",
                serializedFormClass, replacement.getClass());

        // Verify that the SerializedForm captured the same data
        Field sfName = serializedFormClass.getDeclaredField("name");
        sfName.setAccessible(true);
        assertEquals("test-env-source", sfName.get(replacement));

        Field sfOrdinal = serializedFormClass.getDeclaredField("ordinal");
        sfOrdinal.setAccessible(true);
        assertEquals(123, sfOrdinal.getInt(replacement));

        Field sfProperties = serializedFormClass.getDeclaredField("properties");
        sfProperties.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> capturedProps = (Map<String, String>) sfProperties.get(replacement);
        assertEquals("SerializedForm should contain the same properties map", testEnv, capturedProps);
    }
}
