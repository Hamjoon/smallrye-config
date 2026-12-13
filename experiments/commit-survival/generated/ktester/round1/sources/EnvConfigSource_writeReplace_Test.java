package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Modifier;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_writeReplace_Test {

    /**
     * Verify that {@code writeReplace()} returns an instance of the expected
     * serialization proxy class (the inner class {@code Ser} of {@link EnvConfigSource}).
     */
    @Test
    void writeReplaceReturnsSerInstance() {
        // Arrange – a minimal EnvConfigSource instance
        Map<String, String> env = Map.of("TEST_KEY", "value");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        // Act – invoke the package‑private method directly (test class is in the same package)
        Object replacement = source.writeReplace();
        // Assert – the returned object must be non‑null and be the inner class named "Ser"
        assertNotNull(replacement, "writeReplace() must not return null");
        Class<?> replacementClass = replacement.getClass();
        // The proxy class is a non‑static inner class, its simple name is "Ser"
        assertEquals("Ser", replacementClass.getSimpleName(), "The replacement object should be an instance of the inner class Ser");
        // It must be defined inside EnvConfigSource
        assertEquals(EnvConfigSource.class, replacementClass.getEnclosingClass(), "The replacement class should be enclosed by EnvConfigSource");
    }

    /**
     * Verify that serialising an {@link EnvConfigSource} works via the
     * {@code writeReplace()} proxy and that deserialisation yields a functional
     * {@link EnvConfigSource} instance.
     */
    @Test
    void serializationViaWriteReplaceWorks() throws Exception {
        // Arrange – create a source with a couple of properties
        Map<String, String> env = Map.of("MY_PROP", "hello", "ANOTHER_PROP", "world");
        EnvConfigSource original = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        // Act – serialise the object (writeReplace will be invoked automatically)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }
        // Deserialise
        Object deserialized;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            deserialized = ois.readObject();
        }
        // Assert – the deserialized object must be an EnvConfigSource and retain the data
        assertTrue(deserialized instanceof EnvConfigSource, "Deserialized object should be an instance of EnvConfigSource");
        EnvConfigSource recovered = (EnvConfigSource) deserialized;
        // The recovered source should return the same values as the original
        assertEquals("hello", recovered.getValue("MY_PROP"));
        assertEquals("world", recovered.getValue("ANOTHER_PROP"));
    }

    /**
     * The proxy returned by {@code writeReplace()} must implement {@link Serializable}
     * because it participates in Java serialization.
     */
    @Test
    void writeReplaceReturnsSerializable() {
        // Arrange
        EnvConfigSource source = new EnvConfigSource(Map.of(), EnvConfigSource.ORDINAL);
        // Act
        Object replacement = source.writeReplace();
        // Assert
        assertTrue(replacement instanceof Serializable, "The replacement object must implement java.io.Serializable");
    }

    /**
     * Each call to {@code writeReplace()} should produce a new proxy instance;
     * the method must not cache the result.
     */
    @Test
    void writeReplaceReturnsDistinctInstances() {
        // Arrange
        EnvConfigSource source = new EnvConfigSource(Map.of(), EnvConfigSource.ORDINAL);
        // Act
        Object first = source.writeReplace();
        Object second = source.writeReplace();
        // Assert
        assertNotSame(first, second, "Subsequent invocations of writeReplace() must return distinct objects");
    }

    /**
     * The proxy class should be declared as {@code private static} to keep the
     * serialization implementation encapsulated.
     */
    @Test
    void writeReplaceProxyClassModifiers() {
        // Arrange
        EnvConfigSource source = new EnvConfigSource(Map.of(), EnvConfigSource.ORDINAL);
        Object replacement = source.writeReplace();
        Class<?> serClass = replacement.getClass();
        // Act
        int modifiers = serClass.getModifiers();
        // Assert
        assertTrue(Modifier.isPrivate(modifiers), "Ser class should be private");
        assertTrue(Modifier.isStatic(modifiers), "Ser class should be static");
    }

    /**
     * Verify that the proxy does not expose the original {@code EnvConfigSource}
     * class directly (i.e., the returned object's class is not {@code EnvConfigSource}).
     */
    @Test
    void writeReplaceDoesNotExposeOriginalInstance() {
        // Arrange
        EnvConfigSource source = new EnvConfigSource(Map.of(), EnvConfigSource.ORDINAL);
        // Act
        Object replacement = source.writeReplace();
        // Assert
        assertNotEquals(EnvConfigSource.class, replacement.getClass(), "writeReplace() must return a different class, not EnvConfigSource itself");
    }

    /**
     * Serialise the proxy returned by {@code writeReplace()} and deserialise it.
     * The deserialized object should be a functional {@link EnvConfigSource}
     * with the same name, ordinal and property map as the original source.
     */
    @Test
    void writeReplaceSerializationRoundTrip() throws Exception {
        // Arrange – a source with a few distinct properties
        Map<String, String> env = Map.of("MY_PROP", "hello", "ANOTHER_PROP", "world", "NUM_123", "42");
        EnvConfigSource original = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        // Act – obtain the proxy and perform a Java serialization round‑trip
        Object proxy = original.writeReplace();
        // Serialise the proxy
        byte[] serialized;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(proxy);
            oos.flush();
            serialized = baos.toByteArray();
        }
        // Deserialise
        Object deserialized;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
            ObjectInputStream ois = new ObjectInputStream(bais)) {
            deserialized = ois.readObject();
        }
        // Assert – the result must be an EnvConfigSource with matching state
        assertTrue(deserialized instanceof EnvConfigSource, "Deserialized object should be an EnvConfigSource");
        EnvConfigSource recovered = (EnvConfigSource) deserialized;
        // Name and ordinal are defined in the superclass; use the public getters
        assertEquals(EnvConfigSource.NAME, recovered.getName(), "Recovered source must retain the original name");
        assertEquals(EnvConfigSource.ORDINAL, recovered.getOrdinal(), "Recovered source must retain the original ordinal");
        // Verify each property value
        for (String key : env.keySet()) {
            assertEquals(env.get(key), recovered.getValue(key), "Property '" + key + "' must be preserved after deserialization");
        }
        // Also ensure the set of property names matches
        Set<String> expectedNames = env.keySet();
        assertEquals(expectedNames, recovered.getPropertyNames(), "Property name set must be identical after deserialization");
    }
}
