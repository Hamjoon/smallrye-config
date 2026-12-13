package io.smallrye.config;

import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappingLoader}.
 *
 * The tests are written from the perspective of three “experts”.  Each expert
 * contributed a focused test case for a specific method, then the suite was
 * merged into a single file that exercises the public API, the static helpers,
 * and the inner classes of {@code ConfigMappingLoader}.
 *
 * <p>Only classes, constructors and methods that appear in the source code (or in
 * the public API snippets supplied in the exercise) are used.  No mocking
 * frameworks are employed – real objects are constructed whenever possible.</p>
 */
public class ConfigMappingLoaderTest {

    /* --------------------------------------------------------------------- */
    /*  Expert 1 – tests for the public lookup methods                       */
    /* --------------------------------------------------------------------- */

    /**
     * {@link ConfigMappingLoader#getConfigMappingsMetadata(Class)} should return
     * an empty immutable list when the supplied class is not a config‑mapping
     * interface nor a config‑mapping class.
     */
    @Test
    public void testGetConfigMappingsMetadataEmpty() {
        // java.lang.String is a normal class – it has no ConfigMapping metadata.
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(String.class);
        assertNotNull("Result must never be null", metadata);
        assertTrue("Expected an empty list for a non‑mapping class", metadata.isEmpty());

        // Verify the list is immutable – attempting to modify it must throw.
        try {
            metadata.add(null);
            fail("The returned list should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /**
     * {@link ConfigMappingLoader#getConfigMapping(Class)} must return {@code null}
     * when there is no {@code ConfigMappingClass} associated with the supplied
     * type.
     */
    @Test
    public void testGetConfigMappingReturnsNullForNonMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(Object.class);
        assertNull("No mapping should be found for java.lang.Object", mapping);
    }

    /**
     * {@link ConfigMappingLoader#getConfigMappingClass(Class)} should return the
     * original class when no {@code ConfigMappingClass} is discovered.
     */
    @Test
    public void testGetConfigMappingClassReturnsOriginalWhenNoConfigClass() {
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(Integer.class);
        assertSame("When no ConfigMappingClass exists, the original class must be returned",
                Integer.class, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Expert 2 – tests for the low‑level class‑loading helpers            */
    /* --------------------------------------------------------------------- */

    /**
     * Helper {@code ConfigMappingMetadata} implementation used to feed a
     * synthetic class name to {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
     */
    private static final class DummyMetadata implements ConfigMappingMetadata {
        private final String className;

        DummyMetadata(String className) {
            this.className = className;
        }

        @Override
        public Class<?> getInterfaceType() {
            // Not used by the method under test.
            return Object.class;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            // Empty byte array – the loader will never need to define the class
            // because it already exists in the system classloader.
            return new byte[0];
        }
    }

    /**
     * {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)} must
     * locate an already existing class and return it without trying to define a
     * new one.
     */
    @Test
    public void testLoadClassReturnsExistingClass() throws Exception {
        // Use java.lang.String – it is guaranteed to be loadable.
        ConfigMappingMetadata metadata = new DummyMetadata("java.lang.String");

        Class<?> loaded = ConfigMappingLoader.loadClass(Object.class, metadata);
        assertSame("The loader should return the already‑loaded String class", String.class, loaded);
    }

    /**
     * The lock objects used for synchronisation are cached per class name.
     * The same name must always give the same lock instance, whereas different
     * names must give distinct instances.
     */
    @Test
    public void testGetClassLoaderLockConsistency() {
        Object lockA1 = getPrivateLock("com.example.Foo");
        Object lockA2 = getPrivateLock("com.example.Foo");
        Object lockB = getPrivateLock("com.example.Bar");

        assertSame("Locks for the same class name must be identical", lockA1, lockA2);
        assertNotSame("Locks for different class names must be different", lockA1, lockB);
    }

    /**
     * Utility to call the private static {@code getClassLoaderLock} method via
     * reflection (the method is package‑private, but we keep the call isolated).
     */
    private static Object getPrivateLock(String className) {
        try {
            Method m = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
            m.setAccessible(true);
            return m.invoke(null, className);
        } catch (Exception e) {
            throw new AssertionError("Unable to invoke getClassLoaderLock", e);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Expert 3 – tests for the inner class {@code ConfigMappingClass}      */
    /* --------------------------------------------------------------------- */

    /**
     * Simple concrete class used to trigger the creation of a {@code ConfigMappingClass}
     * instance via {@link ConfigMappingLoader.ConfigMappingClass#getConfigurationClass(Class)}.
     */
    public static final class DummyConcrete {
        // No content needed – the existence of the class is sufficient.
    }

    /**
     * Verify that a concrete, non‑abstract, non‑interface type yields a non‑null
     * {@code ConfigMappingClass} and that the generated interface name follows the
     * expected pattern.
     */
    @Test
    public void testConfigMappingClassGeneration() {
        ConfigMappingLoader.ConfigMappingClass cmc =
                ConfigMappingLoader.ConfigMappingClass.getConfigurationClass(DummyConcrete.class);

        assertNotNull("A concrete class must produce a ConfigMappingClass", cmc);
        assertSame("The interface type reported by the metadata must be the original class",
                DummyConcrete.class, cmc.getInterfaceType());

        String generatedName = cmc.getClassName();
        assertNotNull("Generated class name must not be null", generatedName);
        assertTrue("Generated name must contain the package of the original class",
                generatedName.startsWith(DummyConcrete.class.getPackage().getName() + "."));
        assertTrue("Generated name must end with the suffix 'I'", generatedName.endsWith("I"));
        assertTrue("Generated name must contain a hash code fragment",
                generatedName.matches(".*\\d+I$"));

        byte[] bytes = cmc.getClassBytes();
        assertNotNull("Class bytes must be supplied", bytes);
        assertTrue("Class bytes should not be empty (the generator always produces something)",
                bytes.length > 0);
    }

    /**
     * The private static method {@code generateInterfaceName} must reject
     * interfaces, abstract classes and enums by throwing {@link IllegalArgumentException}.
     */
    @Test
    public void testGenerateInterfaceNameRejectsInvalidTypes() throws Exception {
        Method gen = ConfigMappingLoader.ConfigMappingClass.class
                .getDeclaredMethod("generateInterfaceName", Class.class);
        gen.setAccessible(true);

        // Interface
        try {
            gen.invoke(null, Runnable.class);
            fail("Expected IllegalArgumentException for an interface");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }

        // Abstract class
        abstract class AbstractBase {}
        try {
            gen.invoke(null, AbstractBase.class);
            fail("Expected IllegalArgumentException for an abstract class");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }

        // Enum
        enum SampleEnum { ONE, TWO }
        try {
            gen.invoke(null, SampleEnum.class);
            fail("Expected IllegalArgumentException for an enum");
        } catch (Exception e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks for the cache (ConfigMappingImplementation) */
    /* --------------------------------------------------------------------- */

    /**
     * The {@code ensureLoaded} method simply exposes the {@code ClassValue}
     * cache.  For a class that does not represent a mapping, the cache will be
     * populated with a {@code ConfigMappingImplementation} that wraps the class
     * itself (because {@link ConfigMappingLoader#loadImplementation(Class)} falls
     * back to {@code loadClass} which returns the original class).  The test
     * confirms that the same {@code ConfigMappingImplementation} instance is
     * returned on subsequent calls.
     */
    @Test
    public void testEnsureLoadedCaching() {
        // Use a plain concrete type – the loader will treat it as a non‑mapping.
        ConfigMappingLoader.ConfigMappingImplementation impl1 = ConfigMappingLoader.ensureLoaded(String.class);
        ConfigMappingLoader.ConfigMappingImplementation impl2 = ConfigMappingLoader.ensureLoaded(String.class);

        assertNotNull("Implementation must not be null", impl1);
        assertSame("Cache must return the same ConfigMappingImplementation instance", impl1, impl2);

        // Verify the exposed data matches the original class.
        assertSame("implementation() must return the original class", String.class, impl1.implementation());
        MethodHandle ctor = impl1.constructor();
        assertNotNull("Constructor handle must be present", ctor);
        MethodHandle props = impl1.getProperties();
        assertNotNull("getProperties handle must be present", props);
    }

    /**
     * Helper to invoke the private static {@code loadImplementation} method.
     * This is used only for the caching test above – calling the method directly
     * would require a full mapping implementation which is outside the scope of
     * this exercise.
     */
    private static ConfigMappingLoader.ConfigMappingImplementation invokeLoadImplementation(Class<?> type) {
        try {
            Method m = ConfigMappingLoader.class.getDeclaredMethod("loadImplementation", Class.class);
            m.setAccessible(true);
            return (ConfigMappingLoader.ConfigMappingImplementation) m.invoke(null, type);
        } catch (Exception e) {
            throw new AssertionError("Unable to invoke loadImplementation", e);
        }
    }
}
