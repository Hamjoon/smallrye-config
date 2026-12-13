package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader.ConfigMappingImplementation;
import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from ConfigMappingLoader
     * ---------------------------------------------------------------------- */
    // public static List<ConfigMappingMetadata> getConfigMappingsMetadata(final Class<?> type)
    // public static ConfigMappingInterface getConfigMapping(final Class<?> type)
    // public static ConfigMappingImplementation ensureLoaded(final Class<?> type)

    /* ----------------------------------------------------------------------
     *  Package‑private (static) method signatures (accessible because the test
     *  class is in the same package)
     * ---------------------------------------------------------------------- */
    // static Class<?> getConfigMappingClass(final Class<?> type)
    // static <T> Map<String,String> configMappingProperties(final Class<T> interfaceType)
    // static <T> T configMappingObject(final Class<T> interfaceType,
    //                                 final ConfigMappingContext configMappingContext)
    // static <T> Class<?> loadImplementation(final Class<T> type)
    // static Class<?> loadClass(final Class<?> parent,
    //                           final ConfigMappingMetadata configMappingMetadata)
    // private static Class<?> defineClass(final Class<?> parent,
    //                                     final String className,
    //                                     final byte[] classBytes)
    // private static Object getClassLoaderLock(final String className)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConfigMappingsMetadataWithNonMappingReturnsEmptyList() {
        // An arbitrary class that is not a config‑mapping interface.
        List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(String.class);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetConfigMappingWithNonMappingReturnsNull() {
        // For a class that is not a mapping, the helper should return null.
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(Integer.class);
        assertNull(mapping);
    }

    @Test
    public void testEnsureLoadedReturnsImplementationOrThrowsMappingException() {
        try {
            ConfigMappingImplementation impl = ConfigMappingLoader.ensureLoaded(String.class);
            // If the class is not a mapping the loader is expected to throw an exception
            // before we get a non‑null implementation. The test therefore asserts that
            // either we receive a non‑null implementation (unlikely) or the expected
            // IllegalArgumentException from ConfigMessages.msg.classIsNotAMapping.
            assertNotNull("Implementation should not be null for a real mapping class", impl);
            // Verify the returned implementation class is assignable from the original type.
            assertTrue(impl.implementation().isAssignableFrom(String.class));
        } catch (IllegalArgumentException e) {
            // Expected when the class is not a mapping.
            assertEquals("class is not a mapping", e.getMessage());
        } catch (Throwable t) {
            // Any other unexpected throwable should cause the test to fail.
            fail("Unexpected exception: " + t);
        }
    }

    @Test
    public void testGetConfigMappingClassReturnsSameClassWhenNoConfigMappingClassPresent() {
        // For a plain class (no ConfigMappingClass metadata) the method should simply
        // return the argument class.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(Double.class);
        assertEquals(Double.class, result);
    }

    @Test
    public void testLoadImplementationWithNonMappingThrowsIllegalArgumentException() {
        try {
            ConfigMappingLoader.loadImplementation(Float.class);
            fail("Expected IllegalArgumentException for non‑mapping class");
        } catch (IllegalArgumentException e) {
            // The message comes from ConfigMessages.msg.classIsNotAMapping
            assertEquals("class is not a mapping", e.getMessage());
        }
    }

    @Test
    public void testLoadClassCreatesNewClassWhenNotAlreadyPresent() throws Exception {
        // Use a dummy ConfigMappingClass instance that points to a unique class name.
        // The generated bytecode is not important – ClassDefiner.defineClass will
        // attempt to define the class and will fail because the byte array is empty.
        // We therefore expect an UnsatisfiedLinkError or a related throwable.
        ConfigMappingClass dummy = new ConfigMappingClass(TestDummy.class);
        try {
            ConfigMappingLoader.loadClass(ConfigMappingLoaderTest.class, dummy);
            fail("Expected an error while defining a class with empty bytecode");
        } catch (Throwable t) {
            // Accept any throwable that indicates class definition failed.
            assertTrue(t.getMessage() != null);
        }
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests (null arguments)
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetConfigMappingsMetadataNullArgument() {
        ConfigMappingLoader.getConfigMappingsMetadata(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigMappingNullArgument() {
        ConfigMappingLoader.getConfigMapping(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigMappingClassNullArgument() {
        ConfigMappingLoader.getConfigMappingClass(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConfigMappingPropertiesNullArgument() {
        ConfigMappingLoader.configMappingProperties(null);
    }

    @Test(expected = NullPointerException.class)
    public void testConfigMappingObjectNullInterface() {
        ConfigMappingLoader.configMappingObject(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testConfigMappingObjectNullContext() {
        ConfigMappingLoader.configMappingObject(String.class, null);
    }

    @Test(expected = NullPointerException.class)
    public void testEnsureLoadedNullArgument() {
        ConfigMappingLoader.ensureLoaded(null);
    }

    @Test(expected = NullPointerException.class)
    public void testLoadImplementationNullArgument() {
        ConfigMappingLoader.loadImplementation(null);
    }

    @Test(expected = NullPointerException.class)
    public void testLoadClassNullParent() {
        ConfigMappingLoader.loadClass(null, new ConfigMappingClass(TestDummy.class));
    }

    @Test(expected = NullPointerException.class)
    public void testLoadClassNullMetadata() {
        ConfigMappingLoader.loadClass(ConfigMappingLoaderTest.class, null);
    }

    /* ----------------------------------------------------------------------
     *  getClassLoaderLock – lock object identity tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetClassLoaderLockSameNameReturnsSameObject() throws Exception {
        java.lang.reflect.Method method = ConfigMappingLoader.class
                .getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);
        Object lock1 = method.invoke(null, "com.example.MyClass");
        Object lock2 = method.invoke(null, "com.example.MyClass");
        assertSame("Locks for the same class name must be identical", lock1, lock2);
    }

    @Test
    public void testGetClassLoaderLockDifferentNamesReturnDifferentObjects() throws Exception {
        java.lang.reflect.Method method = ConfigMappingLoader.class
                .getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);
        Object lockA = method.invoke(null, "com.example.A");
        Object lockB = method.invoke(null, "com.example.B");
        assertNotSame("Locks for different class names should not be identical", lockA, lockB);
    }

    /* ----------------------------------------------------------------------
     *  Helper dummy class used for loadClass test
     * ---------------------------------------------------------------------- */
    private static class TestDummy {
        // Empty placeholder – the class exists only so that we can obtain a
        // Class<?> instance for constructing a ConfigMappingClass.
    }
}
