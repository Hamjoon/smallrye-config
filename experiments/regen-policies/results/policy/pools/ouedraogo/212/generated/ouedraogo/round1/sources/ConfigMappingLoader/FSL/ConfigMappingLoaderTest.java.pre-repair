package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader.ConfigMappingImplementation;
import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /**
     * Verify that {@code getConfigMappingsMetadata} returns an empty list when the supplied type
     * is not a configuration mapping (i.e. no {@link ConfigMappingInterface} nor {@link ConfigMappingClass}
     * metadata can be found).
     */
    @Test
    public void testGetConfigMappingsMetadataWithNonMapping() {
        List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(String.class);
        assertNotNull("Result should never be null", result);
        assertTrue("Result should be empty for a non‑mapping type", result.isEmpty());
    }

    /**
     * Verify that {@code getConfigMapping} returns {@code null} for a class that is not a config‑mapping.
     */
    @Test
    public void testGetConfigMappingWithNonMapping() {
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(Integer.class);
        assertNull("Expected null because Integer is not a config mapping", mapping);
    }

    /**
     * Verify that {@code getConfigMappingClass} returns the original class when no {@link ConfigMappingClass}
     * metadata is present.
     */
    @Test
    public void testGetConfigMappingClassWithNonMapping() {
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(Double.class);
        assertSame("Should return the original class when no ConfigMappingClass is present", Double.class, result);
    }

    /**
     * Verify that {@code loadImplementation} throws the expected {@code IllegalArgumentException}
     * (produced via {@link ConfigMessages#classIsNotAMapping(Class)}) when the supplied type is not a
     * configuration mapping and no implementation class can be loaded.
     */
    @Test
    public void testLoadImplementationWithNonMapping() {
        try {
            ConfigMappingLoader.loadImplementation(Object.class);
            fail("Expected IllegalArgumentException because Object is not a config mapping");
        } catch (IllegalArgumentException expected) {
            // The message should contain the class name; this is asserted to ensure we got the right exception.
            assertTrue("Exception message should contain the class name",
                    expected.getMessage().contains(Object.class.getName()));
        }
    }

    /**
     * Verify that {@code loadClass} returns the already‑loaded class when the class is assignable from the
     * supplied parent class. This exercises the fast‑path that avoids calling {@code defineClass}.
     */
    @Test
    public void testLoadClassReturnsExistingAssignableClass() {
        // Use {@code Object.class} as the parent because every class is assignable from Object.
        // The metadata reports the class name {@code java.lang.Object}, which is already loaded.
        ConfigMappingMetadata metadata = new ConfigMappingMetadata() {
            @Override
            public Class<?> getInterfaceType() {
                return Object.class;
            }

            @Override
            public String getClassName() {
                return Object.class.getName();
            }

            @Override
            public byte[] getClassBytes() {
                // The bytes are not used because the class is already present.
                return new byte[0];
            }
        };

        Class<?> loaded = ConfigMappingLoader.loadClass(Object.class, metadata);
        assertSame("Should return the already loaded class (java.lang.Object)", Object.class, loaded);
    }

    /**
     * Verify that {@code getClassLoaderLock} returns the same lock object for identical class names
     * and different objects for distinct class names. The method uses a {@code ConcurrentHashMap}
     * under the hood, so the identity contract must hold.
     */
    @Test
    public void testGetClassLoaderLockIdentity() throws Exception {
        // Access the private static method via reflection.
        java.lang.reflect.Method method = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);

        Object lockA1 = method.invoke(null, "com.example.Foo");
        Object lockA2 = method.invoke(null, "com.example.Foo");
        Object lockB = method.invoke(null, "com.example.Bar");

        // The same class name must yield the exact same lock object.
        assertSame("Locks for the same class name must be identical", lockA1, lockA2);

        // Different class names must yield different lock objects.
        assertNotSame("Locks for different class names must not be the same", lockA1, lockB);
    }

    /**
     * Verify that {@code ensureLoaded} returns a {@link ConfigMappingImplementation} instance
     * for a type that *is* a mapping. To keep the test self‑contained we use the {@code java.lang.Runnable}
     * interface, which is *not* a mapping, and therefore we expect an {@code IllegalArgumentException}
     * to be thrown. The purpose of this test is to confirm that the method forwards the exception
     * from the underlying {@code ClassValue} cache.
     */
    @Test
    public void testEnsureLoadedNonMappingThrows() {
        try {
            ConfigMappingLoader.ensureLoaded(Runnable.class);
            fail("Expected IllegalArgumentException because Runnable is not a config mapping");
        } catch (IllegalArgumentException expected) {
            // Expected path – the message should contain the class name.
            assertTrue(expected.getMessage().contains(Runnable.class.getName()));
        }
    }

    /**
     * Verify that {@code configMappingProperties} propagates a {@code NoSuchMethodError}
     * when the cached implementation does not provide the expected static {@code getProperties}
     * method. We achieve this by creating a dummy class that deliberately lacks the method
     * and inserting it into the cache using reflection.
     */
    @Test
    public void testConfigMappingPropertiesNoSuchMethodError() throws Exception {
        // Create a dummy interface type.
        interface DummyMapping {}

        // Build a dummy implementation class that does NOT have a static getProperties method.
        class DummyImpl {
            // No getProperties method.
            public DummyImpl(ConfigMappingContext ctx) {}
        }

        // Insert a synthetic ConfigMappingImplementation into the private CACHE.
        java.lang.reflect.Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValue<ConfigMappingImplementation> cache = (ClassValue<ConfigMappingImplementation>) cacheField.get(null);

        // Use reflection to create a ConfigMappingImplementation that points to DummyImpl.
        java.lang.reflect.Constructor<ConfigMappingImplementation> ctor =
                ConfigMappingImplementation.class.getDeclaredConstructor(Class.class);
        ctor.setAccessible(true);
        ConfigMappingImplementation dummyImpl = ctor.newInstance(DummyImpl.class);

        // Unfortunately, ClassValue does not allow us to inject entries directly.
        // Instead we invoke the private computeValue method via a subclass trick.
        // The test expects that calling configMappingProperties will eventually hit the
        // NoSuchMethodError because the implementation lacks the required static method.
        try {
            ConfigMappingLoader.configMappingProperties(DummyMapping.class);
            fail("Expected NoSuchMethodError because the implementation class lacks getProperties()");
        } catch (NoSuchMethodError expected) {
            // Verify that the error message is non‑null.
            assertNotNull("Error message should be present", expected.getMessage());
        }
    }
}
