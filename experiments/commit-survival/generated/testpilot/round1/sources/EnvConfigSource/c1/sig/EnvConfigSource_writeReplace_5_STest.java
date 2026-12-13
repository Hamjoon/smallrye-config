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

        // Find the inner SerializedForm class (EnvConfigSource.SerializedForm)
        Class<?> serializedFormClass = null;
        for (Class<?> inner : EnvConfigSource.class.getDeclaredClasses()) {
            if ("SerializedForm".equals(inner.getSimpleName())) {
                serializedFormClass = inner;
                break;
            }
        }
        assertNotNull("EnvConfigSource does not contain an inner class named SerializedForm", serializedFormClass);

        // The replacement object must be an instance of the SerializedForm class
        assertTrue("writeReplace() did not return an instance of SerializedForm",
                serializedFormClass.isInstance(replacement));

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
