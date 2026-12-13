package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader.ConfigMappingImplementation;
import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /**
     * Helper class used to provide real class bytes for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
     */
    public static class DummyImplementation {
        public DummyImplementation() {
        }

        public static Map<String, String> getProperties() {
            return Map.of();
        }
    }

    /**
     * Minimal {@link ConfigMappingMetadata} implementation used in tests that need to supply
     * a class name and the corresponding byte‑code.
     */
    private static class DummyMetadata implements ConfigMappingMetadata {
        private final String className;
        private final byte[] classBytes;

        DummyMetadata(String className, byte[] classBytes) {
            this.className = className;
            this.classBytes = classBytes;
        }

        @Override
        public Class<?> getInterfaceType() {
            return DummyImplementation.class;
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
     * ----------------------------------------------------------------------
     *  Public method extraction – basic sanity tests
     * ----------------------------------------------------------------------
     */

    @Test
    public void testGetConfigMappingsMetadataReturnsEmptyForNonMapping() {
        // java.lang.String is definitely not a SmallRye Config mapping
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(String.class);
        assertNotNull(metadata);
        assertTrue(metadata.isEmpty());
    }

    @Test
    public void testGetConfigMappingReturnsNullForNonMapping() {
        // No mapping interface should be found for java.lang.Integer
        ConfigMappingInterface mapping = ConfigMappingLoader.getConfigMapping(Integer.class);
        assertNull(mapping);
    }

    @Test
    public void testGetConfigMappingClassReturnsSameClassWhenNoMappingClassFound() {
        // For a class that is not a @ConfigProperties class the loader must simply return the original class
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(Long.class);
        assertEquals(Long.class, result);
    }

    @Test
    public void testEnsureLoadedThrowsIllegalArgumentExceptionWhenClassIsNotMapping() {
        try {
            ConfigMappingLoader.ensureLoaded(Double.class);
            fail("Expected IllegalArgumentException because Double is not a Config mapping");
        } catch (IllegalArgumentException e) {
            // The message comes from ConfigMessages.classIsNotAMapping – we only check the type here.
            assertTrue(e.getMessage().contains("is not a mapping"));
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  Edge‑case & exception handling tests for the reflective helper methods
     * ----------------------------------------------------------------------
     */

    @Test
    public void testConfigMappingPropertiesThrowsIllegalArgumentExceptionForNonMapping() {
        try {
            ConfigMappingLoader.configMappingProperties(String.class);
            fail("Expected IllegalArgumentException because String is not a Config mapping");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("is not a mapping"));
        }
    }

    @Test
    public void testConfigMappingObjectThrowsIllegalArgumentExceptionForNonMapping() {
        ConfigMappingContext dummyContext = null; // we never reach the call that uses it
        try {
            ConfigMappingLoader.configMappingObject(String.class, dummyContext);
            fail("Expected IllegalArgumentException because String is not a Config mapping");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("is not a mapping"));
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for the internal locking mechanism (getClassLoaderLock)
     * ----------------------------------------------------------------------
     */

    @Test
    public void testGetClassLoaderLockReturnsSameObjectForSameClassName() throws Exception {
        // Use reflection to call the private static method
        java.lang.reflect.Method method = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);
        Object lock1 = method.invoke(null, "com.example.Test");
        Object lock2 = method.invoke(null, "com.example.Test");
        assertSame("Locks for the same class name must be the same instance", lock1, lock2);
    }

    @Test
    public void testGetClassLoaderLockReturnsDifferentObjectsForDifferentClassNames() throws Exception {
        java.lang.reflect.Method method = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        method.setAccessible(true);
        Object lock1 = method.invoke(null, "com.example.Foo");
        Object lock2 = method.invoke(null, "com.example.Bar");
        assertNotSame("Locks for different class names must be different instances", lock1, lock2);
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}
     *  – using a real class that is already loaded to avoid the defineClass path.
     * ----------------------------------------------------------------------
     */

    @Test
    public void testLoadClassReturnsAlreadyLoadedClass() throws Exception {
        // Obtain the byte‑code of DummyImplementation (already compiled by the test harness)
        String classResource = DummyImplementation.class.getName().replace('.', '/') + ".class";
        InputStream is = DummyImplementation.class.getClassLoader().getResourceAsStream(classResource);
        assertNotNull("Unable to locate class bytes for DummyImplementation", is);
        byte[] classBytes = is.readAllBytes();

        DummyMetadata metadata = new DummyMetadata(DummyImplementation.class.getName(), classBytes);

        java.lang.reflect.Method loadClassMethod = ConfigMappingLoader.class.getDeclaredMethod("loadClass", Class.class, ConfigMappingMetadata.class);
        loadClassMethod.setAccessible(true);

        Class<?> loaded = (Class<?>) loadClassMethod.invoke(null, ConfigMappingLoaderTest.class, metadata);
        assertEquals("loadClass should return the already loaded class", DummyImplementation.class, loaded);
    }

    /**
     * ----------------------------------------------------------------------
     *  Tests for {@link ConfigMappingImplementation} basic behaviour
     * ----------------------------------------------------------------------
     */

    @Test
    public void testConfigMappingImplementationReflectiveAccess() throws Exception {
        // The implementation class must have a constructor (ConfigMappingContext) and a static getProperties method.
        // DummyImplementation satisfies both requirements.
        ConfigMappingImplementation impl = new ConfigMappingImplementation(DummyImplementation.class);

        // Verify that the implementation class is stored correctly
        assertEquals(DummyImplementation.class, impl.implementation());

        // Verify that we can invoke the constructor handle with a dummy ConfigMappingContext (null is acceptable for the test)
        MethodHandle ctor = impl.constructor();
        Object instance = ctor.invokeExact((ConfigMappingContext) null);
        assertNotNull("Constructor should create an instance", instance);
        assertTrue(instance instanceof DummyImplementation);

        // Verify that the getProperties handle returns an empty map (as defined in DummyImplementation)
        MethodHandle propsHandle = impl.getProperties();
        Object props = propsHandle.invoke();
        assertTrue("getProperties should return a Map", props instanceof Map);
        assertTrue("The map should be empty", ((Map<?, ?>) props).isEmpty());
    }

    /**
     * ----------------------------------------------------------------------
     *  Helper to read class bytes – used by the loadClass test above.
     * ----------------------------------------------------------------------
     */
    private static byte[] readClassBytes(Class<?> clazz) throws IOException {
        String resource = clazz.getName().replace('.', '/') + ".class";
        try (InputStream is = clazz.getClassLoader().getResourceAsStream(resource)) {
            if (is == null) {
                throw new IOException("Class resource not found: " + resource);
            }
            return is.readAllBytes();
        }
    }
}
