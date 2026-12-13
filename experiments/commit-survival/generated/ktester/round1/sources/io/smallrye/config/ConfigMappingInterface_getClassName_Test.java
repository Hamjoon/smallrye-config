package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getClassName_Test {

    private ConfigMappingInterface configMappingInterface;

    interface Inner {
    }

//     interface Inner {
    }

//     interface Inner {
    }

//     interface Inner {
    }

    // A simple interface used only for testing purposes
    interface TestInterface {
    }

    interface AnotherTestInterface {
    }

    /**
     * Simple configuration interface for the “standard behavior” group.
     */
    interface TestConfig {
    }

    /**
     * Outer class containing an inner interface for the inner‑class test.
     */
    static class Outer {

        interface Inner {
        }
    }

//     interface Inner {
    }

//     interface Inner {
    }

    /**
     * Generic configuration interface for the generic‑type test.
     */
    interface GenericConfig<T> {
    }

    /**
     * Interface used for concurrent‑access verification.
     */
    interface ConcurrentConfig {
    }

    /**
     * Serializable configuration interface for the serialization test.
     */
    interface SerializableConfig extends java.io.Serializable {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a ConfigMappingInterface instance with the minimal required arguments.
        // NO_TYPES and NO_PROPERTIES are provided by the class itself.
        configMappingInterface = new ConfigMappingInterface(TestInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly necessary)
        configMappingInterface = null;
    }

    static Stream<Arguments> standardBehaviorProvider() {
        return Stream.of(Arguments.of(TestConfig.class, TestConfig.class.getName()), Arguments.of(java.util.Map.class, java.util.Map.class.getName()));
    }

    /**
     * Uses reflection to set the private final {@code className} field.
     *
     * @param target    the {@link ConfigMappingInterface} instance to mutate
     * @param newValue  the new value for the field (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setClassNameViaReflection(ConfigMappingInterface target, String newValue) throws Exception {
        Field field = ConfigMappingInterface.class.getDeclaredField("className");
        field.setAccessible(true);
        // Remove the final modifier (required for JDK 12+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        field.set(target, newValue);
    }

    /**
     * Serializes an object to a byte array using standard Java serialization.
     */
    private static byte[] serialize(Object obj) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(obj);
            out.flush();
            return bos.toByteArray();
        }
    }

    @Test
    void getClassName_returnsExpectedValue() {
        // Expected format: interfaceName + interfaceName.hashCode() + "Impl"
        String expected = TestInterface.class.getName() + TestInterface.class.getName().hashCode() + "Impl";
        String actual = configMappingInterface.getClassName();
        assertNotNull(actual, "Class name should not be null");
        assertEquals(expected, actual, "Class name does not match the expected format");
    }

    @Test
    void getClassName_isConsistentAcrossCalls() {
        String first = configMappingInterface.getClassName();
        String second = configMappingInterface.getClassName();
        assertEquals(first, second, "Class name should be consistent across multiple invocations");
    }

    @Test
    void getClassName_differsForDifferentInterfaces() {
        ConfigMappingInterface another = new ConfigMappingInterface(AnotherTestInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        String name1 = configMappingInterface.getClassName();
        String name2 = another.getClassName();
        assertNotEquals(name1, name2, "Class names for different interfaces should differ");
    }

    /**
     * Verifies that {@code getClassName()} returns the fully‑qualified name of the
     * supplied configuration interface.
     */
    @ParameterizedTest(name = "[{index}] interface={0}")
    @MethodSource("standardBehaviorProvider")
    void getClassName_returnsFullyQualifiedInterfaceName(Class<?> iface, String expectedName) {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(iface);
        assertEquals(expectedName, cmi.getClassName(), "Class name should match the fully‑qualified interface name");
    }

    @Test
    void getClassName_isIdempotent() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        String first = cmi.getClassName();
        String second = cmi.getClassName();
        assertEquals(first, second, "Multiple invocations must return the same value");
    }

    @Test
    void getClassName_returnsNullWhenClassNameFieldIsNull() throws Exception {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        setClassNameViaReflection(cmi, null);
        assertNull(cmi.getClassName(), "When className is null the getter should return null");
    }

    @Test
    void getClassName_resolvesInnerInterfaceName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(Outer.Inner.class);
        String expected = Outer.Inner.class.getName();
        assertEquals(expected, cmi.getClassName(), "Inner interface name must be reported as the binary name (Outer$Inner)");
    }

    @Test
    void getClassName_resolvesGenericInterfaceRawName() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(GenericConfig.class);
        String expected = GenericConfig.class.getName();
        assertEquals(expected, cmi.getClassName(), "Generic interface should be reported using its raw type name");
    }

    @Test
    void getClassName_isThreadSafeUnderConcurrentAccess() throws Exception {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(ConcurrentConfig.class);
        String expected = ConcurrentConfig.class.getName();
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<String>> tasks = Collections.nCopies(threadCount, cmi::getClassName);
        List<Future<String>> futures = executor.invokeAll(tasks);
        executor.shutdownNow();
        for (Future<String> f : futures) {
            assertEquals(expected, f.get(), "All concurrent invocations must return the same fully‑qualified name");
        }
    }

    @Test
    void getClassName_returnsEmptyStringWhenClassNameFieldIsEmpty() throws Exception {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(TestConfig.class);
        setClassNameViaReflection(cmi, "");
        assertEquals("", cmi.getClassName(), "When className is an empty string the getter should return the empty string");
    }

    @Test
    void getClassName_isPreservedAfterSerialization() throws Exception {
        ConfigMappingInterface original = ConfigMappingInterface.getConfigurationInterface(SerializableConfig.class);
        byte[] serialized = serialize(original);
        ConfigMappingInterface deserialized = deserialize(serialized);
        assertEquals(SerializableConfig.class.getName(), deserialized.getClassName(), "Deserialized instance must retain the original className");
    }

    /**
     * Deserializes an object from a byte array using standard Java serialization.
     */
    @SuppressWarnings("unchecked")
    private static <T> T deserialize(byte[] data) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
            ObjectInputStream in = new ObjectInputStream(bis)) {
            return (T) in.readObject();
        }
    }
}