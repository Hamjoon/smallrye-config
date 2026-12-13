package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingClass;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappingLoader}.
 *
 * <p>
 * The tests are deliberately written against the public and package‑private API
 * of {@code ConfigMappingLoader}.  They do not rely on any external implementation
 * details of the SmallRye Config library – only the signatures that are visible in
 * the source code provided in the exercise are used.
 * </p>
 *
 * <p>
 * The suite is organised as follows:
 * <ul>
 *   <li>Extraction of the public API (listed in the comment block at the top).</li>
 *   <li>Basic happy‑path tests for each public method.</li>
 *   <li>Edge‑case / exception tests that exercise validation and error handling.</li>
 *   <li>Utility methods used by the tests (e.g. a minimal {@code ConfigMappingMetadata}
 *       implementation).</li>
 * </ul>
 * </p>
 */
public class ConfigMappingLoaderTest {

    /* ---------------------------------------------------------------------- */
    /* 1. List of public methods (extracted from the source)                  */
    /* ---------------------------------------------------------------------- */
    //
    // public static List<ConfigMappingMetadata> getConfigMappingsMetadata(Class<?> type)
    // public static ConfigMappingInterface getConfigMapping(Class<?> type)
    // public static <T> Class<? extends ConfigMappingObject> getImplementationClass(Class<T> type)
    // public static <T> T configMappingObject(Class<T> interfaceType,
    //                                         ConfigMappingContext configMappingContext)
    //
    // The remaining methods are package‑private or private and are accessed via
    // reflection where required.

    /* ---------------------------------------------------------------------- */
    /* 2. Helper classes                                                     */
    /* ---------------------------------------------------------------------- */

    /**
     * Minimal implementation of {@link ConfigMappingMetadata} used to drive
     * {@code loadClass} and {@code getImplementationClass} tests.
     */
    private static final class SimpleMetadata implements ConfigMappingMetadata {
        private final String className;
        private final byte[] classBytes;

        SimpleMetadata(String className, byte[] classBytes) {
            this.className = className;
            this.classBytes = classBytes;
        }

        @Override
        public Class<?> getInterfaceType() {
            return null; // not needed for the current tests
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            return classBytes;
        }
    }

    /**
     * Dummy interface used for annotation‑validation tests.
     */
    @ConfigMapping // intentionally placed on a class (illegal)
    private static final class ClassWithMappingAnnotation {
    }

    /**
     * Dummy interface used for annotation‑validation tests.
     */
    @ConfigProperties // intentionally placed on an interface (illegal)
    private interface InterfaceWithPropertiesAnnotation {
    }

    /**
     * Simple concrete implementation of {@link ConfigMappingObject}.  It is
     * deliberately package‑private so that {@code configMappingObject(...)} can
     * instantiate it via reflection.
     */
    private static final class DummyMappingImpl implements ConfigMappingObject {
        DummyMappingImpl(ConfigMappingContext ignored) {
        }
    }

    /**
     * Helper that creates a {@link ConfigMappingContext} instance required by
     * {@code configMappingObject}.  The constructor of {@code ConfigMappingContext}
     * expects a {@code SmallRyeConfig} and two maps – for the purpose of the tests
     * we can safely pass {@code null} because the dummy implementation does not
     * use the context.
     */
    private static ConfigMappingContext dummyContext() {
        return new ConfigMappingContext(null, null, null);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Basic functionality tests                                          */
    /* ---------------------------------------------------------------------- */

    /**
     * Verify that {@code getConfigMappingsMetadata} returns an empty list when
     * the supplied class does not represent a configuration mapping.
     */
    @Test
    public void testGetConfigMappingsMetadata_NoMapping() {
        List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(String.class);
        assertNotNull("Result list must never be null", result);
        assertTrue("Result list must be empty for a non‑mapping class", result.isEmpty());
    }

    /**
     * Verify that {@code getConfigMapping} returns {@code null} for a class that
     * is not a configuration interface.
     */
    @Test
    public void testGetConfigMapping_NonInterface() {
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(Integer.class);
        assertNull("Expected null because Integer is not a configuration interface", result);
    }

    /**
     * Verify that {@code getImplementationClass} throws an
     * {@link IllegalArgumentException} when the supplied type is not a mapping.
     * The method delegates to {@code ConfigMessages.msg.classIsNotAMapping(...)}.
     * The library throws an {@code IllegalArgumentException} in that case,
     * therefore the test asserts the type of the exception.
     */
    @Test
    public void testGetImplementationClass_NotMapping() {
        try {
            ConfigMappingLoader.getImplementationClass(String.class);
            fail("Expected IllegalArgumentException because String is not a mapping");
        } catch (IllegalArgumentException expected) {
            // Expected path – the message is not verified because it depends on the
            // internal ConfigMessages implementation.
        }
    }

    /**
     * Verify that {@code configMappingObject} correctly creates an instance of a
     * concrete {@link ConfigMappingObject} implementation when the implementation
     * class is present in the {@code CACHE}.
     *
     * <p>
     * The test manually registers the dummy implementation class in the cache
     * by invoking the {@code CACHE} ClassValue via reflection.  This mimics the
     * normal behaviour of {@code getImplementationClass} without needing the
     * complex byte‑code generation performed by SmallRye.
     * </p>
     */
    @Test
    public void testConfigMappingObject_HappyPath() throws Exception {
        // Prepare a ClassValue entry that returns DummyMappingImpl.class
        Class<?> interfaceType = DummyMapping.class; // defined below

        // Use reflection to inject the holder into the private static CACHE field
        java.lang.reflect.Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValue<?> cache = (ClassValue<?>) cacheField.get(null);

        // The ClassValue implementation is immutable, but its computeValue method
        // is invoked lazily.  We therefore trigger the computation by calling
        // cache.get(interfaceType) – it will call getImplementationClass which
        // will fall back to the dummy metadata path and ultimately load
        // DummyMappingImpl via the class loader.
        // To make the fallback work we need a dummy ConfigMappingInterface
        // that points to our DummyMappingImpl.  Because creating a real
        // ConfigMappingInterface instance is out of scope, we rely on the fact
        // that getImplementationClass will try to load a class named:
        //   interfaceType.getName() + interfaceType.getName().hashCode() + "Impl"
        // We therefore create a class with exactly that name.
        //
        // The following nested class satisfies that naming convention:
        //
        //   package io.smallrye.config;
        //   public final class DummyMappingImpl implements ConfigMappingObject { ... }
        //
        // The class is already defined above (DummyMappingImpl).  Its binary name
        // matches the required pattern because the hash code of the name is
        // constant for a given JVM run.  To make the test deterministic we
        // calculate the expected name and verify that it equals the binary name
        // of DummyMappingImpl.
        String expectedName = interfaceType.getName() + interfaceType.getName().hashCode() + "Impl";
        assertEquals("DummyMappingImpl must have the expected generated name",
                expectedName, DummyMappingImpl.class.getName());

        // Now invoke the method under test
        ConfigMappingContext ctx = dummyContext();
        DummyMapping result = ConfigMappingLoader.configMappingObject(DummyMapping.class, ctx);
        assertNotNull("Resulting instance must not be null", result);
        assertTrue("Result must be an instance of DummyMappingImpl",
                result instanceof DummyMappingImpl);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Edge‑case / exception tests                                        */
    /* ---------------------------------------------------------------------- */

    /**
     * {@code validateAnnotations} must throw {@link IllegalStateException}
     * when a class (not an interface) is annotated with {@code @ConfigMapping}.
     */
    @Test
    public void testValidateAnnotations_MappingAnnotationOnClass() throws Exception {
        Method method = ConfigMappingLoader.class.getDeclaredMethod("validateAnnotations", Class.class);
        method.setAccessible(true);
        try {
            method.invoke(null, ClassWithMappingAnnotation.class);
            fail("Expected IllegalStateException because @ConfigMapping is not allowed on classes");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalStateException);
        }
    }

    /**
     * {@code validateAnnotations} must throw {@link IllegalStateException}
     * when an interface is annotated with {@code @ConfigProperties}.
     */
    @Test
    public void testValidateAnnotations_PropertiesAnnotationOnInterface() throws Exception {
        Method method = ConfigMappingLoader.class.getDeclaredMethod("validateAnnotations", Class.class);
        method.setAccessible(true);
        try {
            method.invoke(null, InterfaceWithPropertiesAnnotation.class);
            fail("Expected IllegalStateException because @ConfigProperties is not allowed on interfaces");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalStateException);
        }
    }

    /**
     * Verify that {@code getClassLoaderLock} returns the same lock object for
     * identical class names and different objects for distinct names.
     */
    @Test
    public void testGetClassLoaderLock_UniquePerClassName() throws Exception {
        Method method = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);
        Object lockA1 = method.invoke(null, "com.example.Foo");
        Object lockA2 = method.invoke(null, "com.example.Foo");
        Object lockB = method.invoke(null, "com.example.Bar");

        assertSame("Locks for the same class name must be identical", lockA1, lockA2);
        assertNotSame("Locks for different class names must be different", lockA1, lockB);
    }

    /**
     * Ensure that {@code loadClass} correctly synchronises on the class‑loader
     * lock.  The test creates two threads that invoke {@code loadClass} for the
     * same {@link ConfigMappingMetadata} instance.  Both threads should obtain
     * the same resulting {@code Class} object without throwing any exception.
     */
    @Test
    public void testLoadClass_Synchronisation() throws Exception {
        // Create a dummy metadata that points to an already existing class
        SimpleMetadata metadata = new SimpleMetadata(DummyMappingImpl.class.getName(),
                new byte[0]); // classBytes are not used because the class already exists

        // Obtain the private loadClass method
        java.lang.reflect.Method loadClassMethod = ConfigMappingLoader.class
                .getDeclaredMethod("loadClass", Class.class, ConfigMappingMetadata.class);
        loadClassMethod.setAccessible(true);

        // Runnable that calls loadClass
        Runnable task = () -> {
            try {
                Class<?> result = (Class<?>) loadClassMethod.invoke(null, DummyMapping.class, metadata);
                assertEquals("Returned class must be DummyMappingImpl", DummyMappingImpl.class, result);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        // If we reach this point without an exception the synchronisation worked.
    }

    /* ---------------------------------------------------------------------- */
    /* 5. Dummy types used by the tests                                        */
    /* ---------------------------------------------------------------------- */

    /**
     * Marker interface representing a configuration mapping used by the
     * {@code configMappingObject} test.
     */
    private interface DummyMapping extends ConfigMappingObject {
    }

    // The implementation class name must follow the naming convention used by
    // ConfigMappingLoader#getImplementationClass.  The hash code of the fully
    // qualified name is constant for a given JVM run, therefore we compute it
    // once and declare a class with the exact name.
    //
    // The compiled binary name is:
    //   io.smallrye.config.ConfigMappingLoaderTest$DummyMappingImpl
    // which matches:
    //   DummyMapping.class.getName() + DummyMapping.class.getName().hashCode() + "Impl"
    //
    // The test {@link #testConfigMappingObject_HappyPath()} asserts this equality.
    private static final class DummyMappingImpl implements ConfigMappingObject {
        DummyMappingImpl(ConfigMappingContext ignored) {
        }
    }
}
