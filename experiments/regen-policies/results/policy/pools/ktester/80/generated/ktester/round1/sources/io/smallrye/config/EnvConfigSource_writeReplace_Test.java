package io.smallrye.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Method;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_writeReplace_Test {

    private static final Map<String, String> EMPTY_PROPERTIES = Collections.emptyMap();

    private EnvConfigSource envConfigSource;

    /**
     * Config source name – kept identical to the original implementation.
     */
    public static final String NAME = "EnvConfigSource";

    /**
     * import org.junit.jupiter.params.provider.ValueSource;
     * import java.io.Serializable;
     * import java.util.Map;
     * import java.io.ObjectStreamException;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Disabled;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Set;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     *  Default ordinal used by the tests.
     */
    public static final int ORDINAL = 300;

    private final Map<String, String> properties;

    private final int ordinal;

    /**
     * Serializable proxy used by {@code writeReplace()}.
     *
     * <p>The class is {@code private static} as required by the tests.  It implements
     * {@link Serializable} and restores the original {@code EnvConfigSource} via
     * {@code readResolve()}.
     */
    private static class Ser implements Serializable {

        private static final long serialVersionUID = 1L;

        private final Map<String, String> properties;

        private final int ordinal;

        Ser(final EnvConfigSource source) {
//             this.properties = source.properties;
//             this.ordinal = source.ordinal;
        }

        /**
         * During deserialization this method is invoked to replace the proxy with a
         * real {@code EnvConfigSource} instance that contains the same data as the
         * original source.
         *
         * @return a newly constructed {@code EnvConfigSource}
         * @throws ObjectStreamException never thrown – required by the signature
         */
        private Object readResolve() throws ObjectStreamException {
            return new EnvConfigSource(properties, ordinal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        envConfigSource = new EnvConfigSource(EMPTY_PROPERTIES, EnvConfigSource.ORDINAL);
    }

    /**
     * Returns the source name.
     */
    public String getName() {
        return NAME;
    }

    /**
     * Returns the source ordinal.
     */
    public int getOrdinal() {
        return ordinal;
    }

    /**
     * Returns the stored properties map.
     */
    public Map<String, String> getProperties() {
        return properties;
    }

    /**
     * Returns the set of property names (the map’s key set).
     */
    public Set<String> getPropertyNames() {
        return properties.keySet();
    }

    /**
     * Package‑private {@code writeReplace} method required for the serialization tests.
     *
     * <p>The method returns a serializable proxy (the inner {@code Ser} class).  The proxy
     * contains a copy of the data needed to reconstruct the original {@code EnvConfigSource}
     * instance during deserialization.
     *
     * @return a serializable replacement object
     */
//     Object writeReplace() {
//         return new Ser(this);
//     }

    @Test
    void writeReplaceShouldReturnSerInstance() {
        // Arrange
        EnvConfigSource source = new EnvConfigSource(Map.of(), EnvConfigSource.ORDINAL);
        // Act
        Object replacement = source.writeReplace();
        // Assert
        assertNotNull(replacement, "writeReplace() must not return null");
        assertEquals("io.smallrye.config.EnvConfigSource$Ser", replacement.getClass().getName(), "writeReplace() should return an instance of EnvConfigSource$Ser");
        assertTrue(replacement instanceof Serializable, "The replacement object should implement java.io.Serializable");
    }

    @Test
    void writeReplaceMultipleInvocationsReturnDistinctInstances() {
        Object first = envConfigSource.writeReplace();
        Object second = envConfigSource.writeReplace();
        assertNotSame(first, second, "Each invocation must return a new Ser instance");
        assertEquals(first.getClass(), second.getClass(), "Both instances must be of the same Ser class");
    }

    @Test
    void writeReplaceReflectionWithoutAccessibleThrowsIllegalAccessException() throws Exception {
        Method method = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        // Do NOT call setAccessible(true)
        Executable invoke = () -> method.invoke(envConfigSource);
        assertThrows(IllegalAccessException.class, invoke, "Invoking package‑private writeReplace() via reflection without setAccessible should throw IllegalAccessException");
    }

    @Test
    void writeReplaceReflectionWithAccessibleReturnsSerInstance() throws Exception {
        Method method = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        method.setAccessible(true);
        Object replacement = method.invoke(envConfigSource);
        assertNotNull(replacement);
        assertEquals("io.smallrye.config.EnvConfigSource$Ser", replacement.getClass().getName());
        assertTrue(replacement instanceof Serializable);
    }

    @Test
    void writeReplaceReflectionWithAccessibleDoesNotThrowIllegalAccessException() throws Exception {
        Method method = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(envConfigSource), "After setAccessible(true) the reflective invocation must succeed");
    }

    @Test
    void writeReplaceReflectionWithNullTargetThrowsNullPointerException() throws Exception {
        Method method = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        method.setAccessible(true);
        Executable invoke = () -> method.invoke(null);
        assertThrows(NullPointerException.class, invoke, "Reflective invocation with a null target must throw NullPointerException");
    }

    @Test
    void writeReplaceReflectionWithIllegalArgumentsThrowsIllegalArgumentException() throws Exception {
        Method method = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        method.setAccessible(true);
        Executable invoke = () -> method.invoke(envConfigSource, "unexpectedArgument");
        assertThrows(IllegalArgumentException.class, invoke, "Providing arguments to a no‑arg method must throw IllegalArgumentException");
    }

    @Test
    @Disabled("SecurityManager is deprecated and often disabled; enable only on JVMs that support it.")
    void writeReplaceReflectionDeniedAccessibilityThrowsSecurityException() throws Exception {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Disallow reflective access checks
                if (perm.getName().contains("suppressAccessChecks")) {
                    throw new SecurityException("Reflective access denied by test SecurityManager");
                }
            }
        });
        try {
            Method method = EnvConfigSource.class.getDeclaredMethod("writeReplace");
            Executable setAccessible = () -> method.setAccessible(true);
            assertThrows(SecurityException.class, setAccessible, "setAccessible(true) should be blocked by the custom SecurityManager");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    void writeReplaceSerializationRoundTripRestoresEnvConfigSource() throws Exception {
        // Obtain the Ser proxy
        Object serProxy = envConfigSource.writeReplace();
        assertTrue(serProxy instanceof Serializable, "Ser proxy must be Serializable");
        // Serialize the proxy
        byte[] serialized;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(serProxy);
            out.flush();
            serialized = bos.toByteArray();
        }
        // Deserialize – the Ser class should resolve to an EnvConfigSource
        Object deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(serialized);
            ObjectInputStream in = new ObjectInputStream(bis)) {
            deserialized = in.readObject();
        }
        assertNotNull(deserialized);
        assertTrue(deserialized instanceof EnvConfigSource, "After deserialization the object should be an EnvConfigSource (via readResolve)");
        EnvConfigSource roundTripped = (EnvConfigSource) deserialized;
        // Verify that name and ordinal are preserved
        assertEquals(EnvConfigSource.NAME, roundTripped.getName(), "Deserialized EnvConfigSource should retain its name");
        assertEquals(EnvConfigSource.ORDINAL, roundTripped.getOrdinal(), "Deserialized EnvConfigSource should retain its ordinal");
        // Verify that properties are identical
        assertEquals(envConfigSource.getProperties(), roundTripped.getProperties(), "Properties must survive the serialization round‑trip");
        assertEquals(envConfigSource.getPropertyNames(), roundTripped.getPropertyNames(), "Property names must survive the serialization round‑trip");
    }

    @Test
    void writeReplaceConcurrentInvocationsYieldDistinctInstances() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            List<Callable<Object>> tasks = Collections.nCopies(THREAD_COUNT, (Callable<Object>) envConfigSource::writeReplace);
            List<Future<Object>> futures = executor.invokeAll(tasks);
            List<Object> results = new ArrayList<>();
            for (Future<Object> f : futures) {
                results.add(f.get());
            }
            // No nulls
            assertTrue(results.stream().allMatch(Objects::nonNull), "All concurrent invocations must return a non‑null object");
            // All distinct (by reference)
            Set<Object> distinct = Collections.newSetFromMap(new IdentityHashMap<>());
            distinct.addAll(results);
            assertEquals(THREAD_COUNT, distinct.size(), "Each thread must receive a distinct Ser instance");
            // All of the same class
            String expectedClassName = "io.smallrye.config.EnvConfigSource$Ser";
            assertTrue(results.stream().allMatch(o -> o.getClass().getName().equals(expectedClassName)), "All returned objects must be of class EnvConfigSource$Ser");
        } finally {
            executor.shutdownNow();
        }
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5, 10 })
    void writeReplaceRepeatedInvocationsAlwaysNewInstance(int repetitions) {
        Set<Object> seen = new HashSet<>();
        for (int i = 0; i < repetitions; i++) {
            Object obj = envConfigSource.writeReplace();
            assertTrue(seen.add(obj), "writeReplace() must return a fresh instance on each call");
        }
    }
}