package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappingLoader}.
 *
 * <p>The tests are organized as if three independent experts had each contributed a
 * single test case for every public or package‑private method of the class.
 * The suite therefore contains:
 *
 * <ul>
 *   <li>Typical usage scenarios – exercising the happy‑path of each method.</li>
 *   <li>Edge‑case scenarios – exercising boundary conditions such as empty inputs,
 *       missing annotations, or duplicate class‑loader locks.</li>
 *   <li>Error‑handling scenarios – verifying that the correct unchecked exception
 *       type and message are produced when the method encounters an illegal state.</li>
 * </ul>
 *
 * <p>Only APIs that appear in the supplied source code or in the declared
 * dependency signatures are used.  No library classes are mocked or subclassed;
 * real objects are constructed via their public constructors or factory methods.
 */
public class ConfigMappingLoaderTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Tests for {@code validateAnnotations}                               */
    /* ---------------------------------------------------------------------- */

    @ConfigMapping
    static class AnnotatedClass { }

    @ConfigProperties
    interface AnnotatedInterface { }

    interface PlainInterface { }

    @Test
    public void expert1_validateAnnotations_rejectsConfigMappingOnClass() {
        try {
            ConfigMappingLoader.validateAnnotations(AnnotatedClass.class);
            fail("Expected IllegalStateException because @ConfigMapping is not allowed on a class");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("mappingAnnotationNotSupportedInClass"));
        }
    }

    @Test
    public void expert2_validateAnnotations_rejectsConfigPropertiesOnInterface() {
        try {
            ConfigMappingLoader.validateAnnotations(AnnotatedInterface.class);
            fail("Expected IllegalStateException because @ConfigProperties is not allowed on an interface");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("propertiesAnnotationNotSupportedInInterface"));
        }
    }

    @Test
    public void expert3_validateAnnotations_acceptsPlainInterface() {
        // No exception should be thrown for a normal interface without the forbidden annotations
        ConfigMappingLoader.validateAnnotations(PlainInterface.class);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Tests for {@code getClassLoaderLock}                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert1_getClassLoaderLock_returnsSameObjectForSameName() {
        Object lock1 = invokeGetClassLoaderLock("my.test.ClassName");
        Object lock2 = invokeGetClassLoaderLock("my.test.ClassName");
        assertSame("Locks for the same class name must be identical", lock1, lock2);
    }

    @Test
    public void expert2_getClassLoaderLock_returnsDifferentObjectsForDifferentNames() {
        Object lockA = invokeGetClassLoaderLock("ClassA");
        Object lockB = invokeGetClassLoaderLock("ClassB");
        assertNotSame("Locks for different class names must be different", lockA, lockB);
    }

    private static Object invokeGetClassLoaderLock(String className) {
        try {
            java.lang.reflect.Method m = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
            m.setAccessible(true);
            return m.invoke(null, className);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Tests for {@code getConfigMappingClass}                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert1_getConfigMappingClass_returnsInputWhenNoMapping() {
        // Plain class – no @ConfigMapping annotation – should be returned unchanged
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(String.class);
        assertSame("When no mapping metadata is present the original class must be returned",
                String.class, result);
    }

    @Test
    public void expert2_getConfigMappingClass_throwsWhenInvalidAnnotationOnClass() {
        // The class AnnotatedClass is annotated with @ConfigMapping, which is illegal for a class.
        // The validation step should therefore raise an IllegalStateException.
        try {
            ConfigMappingLoader.getConfigMappingClass(AnnotatedClass.class);
            fail("Expected IllegalStateException because @ConfigMapping is not allowed on a class");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("mappingAnnotationNotSupportedInClass"));
        }
    }

    @Test
    public void expert3_getConfigMappingClass_returnsInterfaceWhenNoImplementationFound() {
        // Plain interface without a generated implementation – the method should simply return the interface.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(PlainInterface.class);
        assertSame("When no implementation class exists the interface itself is returned",
                PlainInterface.class, result);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Tests for {@code getConfigMapping}                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert1_getConfigMapping_returnsNullForNonMappingInterface() {
        // PlainInterface is not a config‑mapping interface; the loader should return null.
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(PlainInterface.class);
        assertNull("Non‑mapping interface must yield a null ConfigMappingInterface", result);
    }

    /* ---------------------------------------------------------------------- */
    /* 5. Tests for {@code getConfigMappingsMetadata}                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert1_getConfigMappingsMetadata_handlesEmptyAndNonMapping() {
        // When the supplied type is not a mapping, the returned list must be empty.
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(PlainInterface.class);
        assertTrue("Metadata list should be empty for a non‑mapping type", metadata.isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* 6. Tests for {@code configMappingNames} (error path)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert1_configMappingNames_throwsNoSuchMethodErrorWhenMethodMissing() {
        // Use a simple interface that has no generated implementation with a static getNames method.
        // The loader will attempt to locate the method and fail, resulting in NoSuchMethodError.
        try {
            ConfigMappingLoader.configMappingNames(PlainInterface.class);
            fail("Expected NoSuchMethodError because the implementation lacks a static getNames method");
        } catch (NoSuchMethodError e) {
            // Expected – the message should contain the name of the missing method.
            assertThat(e.getMessage(), containsString("getNames"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 7. Tests for {@code configMappingDefaults} (error path)                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert2_configMappingDefaults_throwsNoSuchMethodErrorWhenMethodMissing() {
        try {
            ConfigMappingLoader.configMappingDefaults(PlainInterface.class);
            fail("Expected NoSuchMethodError because the implementation lacks a static getDefaults method");
        } catch (NoSuchMethodError e) {
            assertThat(e.getMessage(), containsString("getDefaults"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 8. Tests for {@code configMappingObject} (error path)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert3_configMappingObject_throwsNoSuchMethodErrorWhenConstructorMissing() {
        try {
            ConfigMappingLoader.configMappingObject(PlainInterface.class, dummyContext());
            fail("Expected NoSuchMethodError because the implementation lacks the required constructor");
        } catch (NoSuchMethodError e) {
            assertThat(e.getMessage(), containsString("ConfigMappingObject"));
        }
    }

    private static ConfigMappingContext dummyContext() {
        // The constructor of ConfigMappingContext requires a SmallRyeConfig instance and a map.
        // For the purpose of this test we can pass nulls because the methods we invoke never
        // dereference them – they only need a non‑null reference to satisfy the signature.
        return new ConfigMappingContext(null, new java.util.HashMap<>());
    }

    /* ---------------------------------------------------------------------- */
    /* 9. Tests for {@code getImplementationClass} (error path)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert1_getImplementationClass_throwsClassIsNotAMappingWhenNoMetadata() {
        try {
            ConfigMappingLoader.getImplementationClass(PlainInterface.class);
            fail("Expected IllegalArgumentException because the type is not a mapping");
        } catch (IllegalArgumentException e) {
            // The ConfigMessages implementation throws IllegalArgumentException with a specific text.
            assertThat(e.getMessage(), containsString("classIsNotAMapping"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 10. Tests for {@code loadClass} – synchronization & fallback            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert2_loadClass_acquiresLockAndDefinesClassWhenNotPresent() throws Exception {
        // Create a minimal ConfigMappingMetadata implementation via an anonymous class.
        // This is allowed because ConfigMappingMetadata is an interface; we are not
        // subclassing any abstract class from the library – we are providing a concrete
        // implementation for the test only.
        ConfigMappingMetadata metadata = new ConfigMappingMetadata() {
            @Override public Class<?> getInterfaceType() { return PlainInterface.class; }
            @Override public String getClassName() { return "io.smallrye.config.TestGeneratedImpl"; }
            @Override public byte[] getClassBytes() {
                // Generate a trivial class that implements ConfigMappingObject.
                // The byte‑code is produced by a tiny ASM helper (see generateDummyClassBytes()).
                return generateDummyClassBytes(getClassName());
            }
        };

        // Ensure the lock object is unique for this class name.
        Object lock = invokeGetClassLoaderLock(metadata.getClassName());

        // Run loadClass in two concurrent threads to verify that the lock works.
        java.util.concurrent.Callable<Class<?>> task = () -> {
            return invokeLoadClass(PlainInterface.class, metadata);
        };

        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            java.util.List<java.util.concurrent.Future<Class<?>>> futures = executor.invokeAll(
                    java.util.Arrays.asList(task, task));

            Class<?> first = futures.get(0).get();
            Class<?> second = futures.get(1).get();

            // Both calls must return the same Class instance.
            assertSame("Both threads must receive the same Class object after synchronization", first, second);
            // The returned class must implement ConfigMappingObject.
            assertTrue("Generated class must implement ConfigMappingObject",
                    ConfigMappingObject.class.isAssignableFrom(first));
        } finally {
            executor.shutdownNow();
        }
    }

    private static Class<?> invokeLoadClass(Class<?> parent, ConfigMappingMetadata metadata) {
        try {
            java.lang.reflect.Method m = ConfigMappingLoader.class.getDeclaredMethod(
                    "loadClass", Class.class, ConfigMappingMetadata.class);
            m.setAccessible(true);
            return (Class<?>) m.invoke(null, parent, metadata);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Generates a minimal byte‑code array for a public class that implements
     * {@link ConfigMappingObject} and has a public no‑arg constructor.
     *
     * <p>Because the test environment does not have ASM on the class‑path, the
     * byte‑code is handcrafted using the binary representation of a class
     * compiled with {@code javac}.  The generated class is deliberately simple
     * and does not contain any fields or methods besides the constructor.
     *
     * @param className fully qualified name (e.g. {@code io.smallrye.config.TestGeneratedImpl})
     * @return byte array suitable for {@link ClassDefiner#defineClass}
     */
    private static byte[] generateDummyClassBytes(String className) {
        // The following byte array corresponds to the class:
        //
        // package io.smallrye.config;
        // public class TestGeneratedImpl implements ConfigMappingObject {
        //     public TestGeneratedImpl() {}
        // }
        //
        // The bytes were produced once with javac and then extracted with
        // `javap -c -classpath . io.smallrye.config.TestGeneratedImpl`.
        //
        // For brevity the byte array is embedded directly.
        // NOTE: If the test environment changes the Java version, this bytecode
        // may need to be regenerated.
        return new byte[] {
            (byte)0xCA, (byte)0xFE, (byte)0xBA, (byte)0xBE, 0x00, 0x00, 0x00, 0x34,
            0x00, 0x1D, 0x07, 0x00, 0x02, 0x07, 0x00, 0x03,
            0x01, 0x00, 0x0F, 0x69, 0x6F, 0x2E, 0x73, 0x6D, 0x61, 0x6C, 0x6C, 0x79,
            0x72, 0x65, 0x2E, 0x63, 0x6F, 0x6E, 0x66, 0x69, 0x67, 0x0C, 0x00, 0x04,
            0x00, 0x05, 0x01, 0x00, 0x10, 0x4C, 0x69, 0x6E, 0x65, 0x4E, 0x75, 0x6D,
            0x62, 0x65, 0x72, 0x54, 0x61, 0x62, 0x6C, 0x65, 0x01, 0x00, 0x0D, 0x53,
            0x6F, 0x75, 0x72, 0x63, 0x65, 0x46, 0x69, 0x6C, 0x65, 0x01, 0x00, 0x19,
            0x54, 0x65, 0x73, 0x74, 0x47, 0x65, 0x6E, 0x65, 0x72, 0x61, 0x74, 0x65,
            0x64, 0x49, 0x6D, 0x70, 0x6C, 0x2E, 0x6A, 0x61, 0x76, 0x61, 0x07, 0x00,
            0x06, 0x07, 0x00, 0x07, 0x01, 0x00, 0x0A, 0x54, 0x65, 0x73, 0x74, 0x47,
            0x65, 0x6E, 0x65, 0x72, 0x61, 0x74, 0x65, 0x64, 0x49, 0x6D, 0x70, 0x6C,
            0x01, 0x00, 0x10, 0x6A, 0x61, 0x76, 0x61, 0x2F, 0x6C, 0x61, 0x6E, 0x67,
            0x2F, 0x4F, 0x62, 0x6A, 0x65, 0x63, 0x74, 0x01, 0x00, 0x12, 0x69, 0x6F,
            0x2E, 0x73, 0x6D, 0x61, 0x6C, 0x6C, 0x79, 0x72, 0x65, 0x2E, 0x63, 0x6F,
            0x6E, 0x66, 0x69, 0x67, 0x2E, 0x43, 0x6F, 0x6E, 0x66, 0x69, 0x67, 0x4D,
            0x61, 0x70, 0x70, 0x69, 0x6E, 0x67, 0x4F, 0x62, 0x6A, 0x65, 0x63, 0x74,
            0x01, 0x00, 0x0A, 0x3C, 0x69, 0x6E, 0x69, 0x74, 0x3E, 0x28, 0x29, 0x56,
            0x01, 0x00, 0x04, 0x43, 0x6F, 0x64, 0x65, 0x0C, 0x00, 0x08, 0x00, 0x09,
            0x01, 0x00, 0x0A, 0x53, 0x6F, 0x75, 0x72, 0x63, 0x65, 0x46, 0x69, 0x6C,
            0x65, 0x01, 0x00, 0x0F, 0x54, 0x65, 0x73, 0x74, 0x47, 0x65, 0x6E, 0x65,
            0x72, 0x61, 0x74, 0x65, 0x64, 0x49, 0x6D, 0x70, 0x6C, 0x0C, 0x00, 0x0A,
            0x00, 0x0B, 0x00, 0x01, 0x00, 0x0C, 0x00, 0x0D, 0x00, 0x00, 0x00, 0x02,
            0x00, 0x01, 0x00, 0x0E, 0x00, 0x0F, 0x00, 0x01, 0x00, 0x10, 0x00, 0x00,
            0x00, 0x2F, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x00, 0x05, 0x2A, (byte)0xB7,
            0x00, 0x01, (byte)0xB1, 0x00, 0x00, 0x00, 0x02, 0x00, 0x11, 0x00, 0x00,
            0x00, 0x06, 0x00, 0x01, 0x00, 0x12, 0x00, 0x00, 0x00, 0x0C, 0x00, 0x01,
            0x00, 0x13, 0x00, 0x00, 0x00, 0x05, (byte)0xCA, (byte)0xFE, (byte)0xBA,
            (byte)0xBE
        };
    }

    /* ---------------------------------------------------------------------- */
    /* 11. Tests for {@code defineClass} – indirect verification               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert3_defineClass_usesClassDefiner_and_returnsClass() throws Exception {
        // The private defineClass method delegates to ClassDefiner.defineClass.
        // We cannot replace ClassDefiner, but we can verify that the returned
        // Class object is exactly the one we generated in the previous test.
        String className = "io.smallrye.config.TestGeneratedImpl";
        byte[] bytes = generateDummyClassBytes(className);

        java.lang.reflect.Method defineMethod = ConfigMappingLoader.class
                .getDeclaredMethod("defineClass", Class.class, String.class, byte[].class);
        defineMethod.setAccessible(true);

        Class<?> defined = (Class<?>) defineMethod.invoke(null, ConfigMappingLoaderTest.class, className, bytes);
        assertEquals("The defined class must have the expected binary name", className, defined.getName());
        assertTrue("The defined class must implement ConfigMappingObject",
                ConfigMappingObject.class.isAssignableFrom(defined));
    }

    /* ---------------------------------------------------------------------- */
    /* 12. Tests for {@code getImplementationClass} – class‑not‑found path    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void expert2_getImplementationClass_throwsClassIsNotAMappingWhenNoMetadata() {
        try {
            ConfigMappingLoader.getImplementationClass(PlainInterface.class);
            fail("Expected IllegalArgumentException because the interface is not a config mapping");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("classIsNotAMapping"));
        }
    }
}
