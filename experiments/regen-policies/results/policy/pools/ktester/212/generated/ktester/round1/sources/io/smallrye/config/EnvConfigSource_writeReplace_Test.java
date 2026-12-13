package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_writeReplace_Test {

    /**
     * Creates a fresh {@link EnvConfigSource} with a single dummy property.
     */
    private EnvConfigSource createSource() {
        Map<String, String> props = new HashMap<>();
        props.put("TEST_PROP", "value");
        // The constructor used in the original test suite (Map, int)
        return new EnvConfigSource(props, EnvConfigSource.ORDINAL);
    }

    /**
     * Obtains the package‑private {@code writeReplace()} method via reflection.
     */
    private Method getWriteReplaceMethod() throws NoSuchMethodException {
        Method m = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        // The method is package‑private; we deliberately do NOT call setAccessible(true)
        // because the tests that need accessibility are in the same package.
        return m;
    }

    @Test
    void writeReplaceReturnsSerializableReplacement() {
        // Arrange – create an EnvConfigSource with a simple property map
        Map<String, String> props = new HashMap<>();
        props.put("TEST_PROP", "value");
        EnvConfigSource source = new EnvConfigSource(props, 300);
        // Act – invoke the package‑private writeReplace method
        Object replacement = source.writeReplace();
        // Assert – the replacement must be non‑null and implement Serializable
        assertNotNull(replacement, "writeReplace() should not return null");
        assertTrue(replacement instanceof Serializable, "The replacement object should implement java.io.Serializable");
        // Additionally, verify that the replacement class is the expected inner class
        String expectedClassName = EnvConfigSource.class.getName() + "$Ser";
        assertEquals(expectedClassName, replacement.getClass().getName(), "The replacement class name should match the expected inner class");
    }

    @Test
    @DisplayName("Each call to writeReplace() returns a distinct Ser instance")
    void writeReplaceReturnsDistinctInstances() throws Exception {
        EnvConfigSource source = createSource();
        Method m = getWriteReplaceMethod();
        Object first = m.invoke(source);
        Object second = m.invoke(source);
        assertNotSame(first, second, "Two successive calls must return different objects");
    }

    @Test
    @DisplayName("Five successive calls each return a unique Ser instance")
    void fiveDistinctInstances() throws Exception {
        EnvConfigSource source = createSource();
        Method m = getWriteReplaceMethod();
        Set<Object> instances = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            Object o = m.invoke(source);
            assertTrue(instances.add(o), "Instance " + i + " should be unique");
        }
        assertEquals(5, instances.size(), "Exactly five distinct instances expected");
    }

    @Test
    @DisplayName("writeReplace() does not modify the source's property map")
    void writeReplaceHasNoSideEffectsOnProperties() throws Exception {
        Map<String, String> original = new HashMap<>();
        original.put("A", "1");
        original.put("B", "2");
        EnvConfigSource source = new EnvConfigSource(original, EnvConfigSource.ORDINAL);
        // Capture a snapshot of the map before invocation
        Map<String, String> before = new HashMap<>(source.getProperties());
        Method m = getWriteReplaceMethod();
        // invoke – we do not care about the result here
        m.invoke(source);
        Map<String, String> after = source.getProperties();
        assertEquals(before, after, "Property map must remain unchanged after writeReplace()");
    }

    @Test
    @DisplayName("writeReplace() does not alter name or ordinal")
    void writeReplaceDoesNotChangeNameOrOrdinal() throws Exception {
        EnvConfigSource source = createSource();
        String nameBefore = source.getName();
        int ordinalBefore = source.getOrdinal();
        Method m = getWriteReplaceMethod();
        m.invoke(source);
        assertEquals(nameBefore, source.getName(), "Name must stay the same after writeReplace()");
        assertEquals(ordinalBefore, source.getOrdinal(), "Ordinal must stay the same after writeReplace()");
    }

    @Test
    @DisplayName("writeReplace() method has package‑private visibility")
    void writeReplaceHasPackagePrivateVisibility() throws Exception {
        Method m = EnvConfigSource.class.getDeclaredMethod("writeReplace");
        int mods = m.getModifiers();
        assertFalse(Modifier.isPublic(mods), "Method must not be public");
        assertFalse(Modifier.isProtected(mods), "Method must not be protected");
        assertFalse(Modifier.isPrivate(mods), "Method must not be private");
        // package‑private = not (public|protected|private)
    }

    @Test
    @DisplayName("Returned object's class is a static inner class named 'Ser'")
    void replacementIsStaticInnerClassNamedSer() throws Exception {
        EnvConfigSource source = createSource();
        Method m = getWriteReplaceMethod();
        Object replacement = m.invoke(source);
        Class<?> replClass = replacement.getClass();
        assertTrue(replClass.isMemberClass(), "Replacement class should be a member (inner) class");
        assertTrue(Modifier.isStatic(replClass.getModifiers()), "Replacement class should be static");
        assertEquals("Ser", replClass.getSimpleName(), "Replacement class simple name must be 'Ser'");
    }

    @Test
    @DisplayName("Serialization round‑trip yields an EnvConfigSource with same name & ordinal")
    void serializationRoundTripRestoresEnvConfigSource() throws Exception {
        EnvConfigSource original = createSource();
        Method m = getWriteReplaceMethod();
        Object replacement = m.invoke(original);
        // Serialize the replacement object
        byte[] bytes;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(replacement);
            out.flush();
            bytes = bos.toByteArray();
        }
        // Deserialize
        Object deserialized;
        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
            ObjectInputStream in = new ObjectInputStream(bis)) {
            deserialized = in.readObject();
        }
        // The deserialized object should be an EnvConfigSource (the replacement logic
        // inside Ser is expected to return the original source)
        assertTrue(deserialized instanceof EnvConfigSource, "Deserialized object must be an EnvConfigSource");
        EnvConfigSource deserializedSource = (EnvConfigSource) deserialized;
        assertEquals(original.getName(), deserializedSource.getName(), "Name must be preserved after serialization round‑trip");
        assertEquals(original.getOrdinal(), deserializedSource.getOrdinal(), "Ordinal must be preserved after serialization round‑trip");
    }

    @Test
    @DisplayName("Concurrent invocations each obtain a unique Ser instance")
    void concurrentInvocationsYieldUniqueInstances() throws Exception {
        final EnvConfigSource source = createSource();
        final Method method = getWriteReplaceMethod();
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Callable<Object>> tasks = Collections.nCopies(threadCount, () -> method.invoke(source));
            List<Future<Object>> futures = executor.invokeAll(tasks);
            Set<Object> results = new HashSet<>();
            for (Future<Object> f : futures) {
                // rethrow any exception
                Object o = f.get();
                assertNotNull(o, "Returned object must not be null");
                assertTrue(results.add(o), "All returned instances must be distinct");
            }
            assertEquals(threadCount, results.size(), "Each thread should receive a unique Ser instance");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Invoking writeReplace() via reflection with null target throws NullPointerException")
    void invokeWithNullTargetThrowsNPE() throws Exception {
        Method m = getWriteReplaceMethod();
        assertThrows(NullPointerException.class, () -> m.invoke(null));
    }

    @Test
    @DisplayName("Invoking writeReplace() with unexpected arguments throws IllegalArgumentException")
    void invokeWithUnexpectedArgumentsThrowsIAE() throws Exception {
        EnvConfigSource source = createSource();
        Method m = getWriteReplaceMethod();
        Object[] args = new Object[] { "unexpected" };
        assertThrows(IllegalArgumentException.class, () -> m.invoke(source, args));
    }

    @Test
    @DisplayName("Invoking writeReplace() from a different package without setAccessible triggers IllegalAccessException")
    @Disabled("Cannot reliably reproduce IllegalAccessException in the same package; " + "the test is kept for documentation purposes.")
    void illegalAccessFromDifferentPackage() {
        // This test would require loading EnvConfigSource from a different package or using a custom
        // classloader. As the current test class resides in the same package, the method is
        // accessible and no IllegalAccessException is thrown. The test is therefore disabled.
    }

    @Test
    @DisplayName("SecurityManager denying reflective access throws SecurityException")
    @Disabled("SecurityManager is deprecated and often disabled in modern JVMs; " + "the test is retained for completeness but not executed by default.")
    void securityManagerDeniesAccessThrowsSecurityException() throws Exception {
        // Install a SecurityManager that forbids reflective access to package‑private members.
        // This is environment‑specific and may not be allowed in the CI container.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Allow everything except reflective access to package‑private methods
                    if (perm instanceof java.lang.reflect.ReflectPermission) {
                        throw new SecurityException("Reflective access denied by test SecurityManager");
                    }
                }
            });
            Method m = getWriteReplaceMethod();
            EnvConfigSource source = createSource();
            assertThrows(SecurityException.class, () -> m.invoke(source));
        } finally {
            System.setSecurityManager(original);
        }
    }
}
