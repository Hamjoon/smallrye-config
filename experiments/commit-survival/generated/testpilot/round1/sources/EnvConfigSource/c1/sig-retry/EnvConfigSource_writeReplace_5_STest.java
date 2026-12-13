package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvConfigSource_writeReplace_5_STest {

    @Test
    public void testWriteReplace() throws Exception {
        // Create the source under test
        EnvConfigSource source = new EnvConfigSource();

        // Invoke the private writeReplace method via reflection
        Method writeReplace = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        writeReplace.setAccessible(true);
        Object replacement = writeReplace.invoke(source);

        // The replacement must not be null
        assertNotNull("writeReplace() returned null", replacement);

        // The replacement object's class is the serialized form we need to inspect.
        // It may be a private static inner class, so we simply use the runtime class.
        Class<?> serializedFormClass = replacement.getClass();

        // Verify that the replacement object is indeed a SerializedForm (or compatible) instance.
        // The class name should contain "SerializedForm" to give us confidence.
        assertTrue("Returned object is not a SerializedForm implementation",
                serializedFormClass.getSimpleName().contains("SerializedForm")
                        || serializedFormClass.getName().contains("SerializedForm"));

        // Verify that the SerializedForm contains the same name, ordinal and properties as the source

        // name
        Field nameField = serializedFormClass.getDeclaredField("name");
        nameField.setAccessible(true);
        String serializedName = (String) nameField.get(replacement);
        assertEquals("Serialized name differs from source name", source.getName(), serializedName);

        // ordinal
        Field ordinalField = serializedFormClass.getDeclaredField("ordinal");
        ordinalField.setAccessible(true);
        int serializedOrdinal = (int) ordinalField.get(replacement);
        assertEquals("Serialized ordinal differs from source ordinal", source.getOrdinal(), serializedOrdinal);

        // properties map
        Field propsField = serializedFormClass.getDeclaredField("properties");
        propsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> serializedProps = (Map<String, String>) propsField.get(replacement);
        assertEquals("Serialized properties map differs from source properties", source.getProperties(), serializedProps);
    }
}
