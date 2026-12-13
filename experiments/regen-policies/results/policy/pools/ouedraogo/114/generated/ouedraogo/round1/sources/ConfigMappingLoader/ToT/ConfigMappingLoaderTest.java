package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import io.smallrye.config.ConfigMappingLoader.ConfigMappingObjectHolder;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* --------------------------------------------------------------
     * Helper types used by the tests
     * -------------------------------------------------------------- */

    // A simple class – not a config mapping – used for the “plain” cases.
    public static class PlainClass {
    }

    // A simple interface – not a config mapping – used for the “plain” cases.
    public interface PlainInterface {
    }

    // Minimal ConfigMappingMetadata implementation for loadClass tests.
    private static class DummyMetadata implements ConfigMappingMetadata {
        private final Class<?> iface;

        DummyMetadata(Class<?> iface) {
            this.iface = iface;
        }

        @Override
        public Class<?> getInterfaceType() {
            return iface;
        }

        @Override
        public String getClassName() {
            // Return the real class name so that loadClass can find it via the parent
            // class loader.
            return iface.getName();
        }

        @Override
        public byte[] getClassBytes() {
            // Not used because the class will already be found.
            return new byte[0];
        }
    }

    /* --------------------------------------------------------------
     * Tests for public static methods
     * -------------------------------------------------------------- */

    @Test
    public void testGetConfigMappingsMetadataReturnsEmptyForNonMapping() {
        // PlainClass does not implement ConfigMappingInterface nor ConfigMappingClass,
        // therefore the returned list must be empty.
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(PlainClass.class);
        assertNotNull(metadata);
        assertTrue(metadata.isEmpty());
    }

    @Test
    public void testGetConfigMappingReturnsNullForNonMapping() {
        // For a class that is not a generated config mapping the helper returns null.
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(PlainClass.class);
        assertNull(result);
    }

    @Test
    public void testGetConfigMappingClassReturnsSameClassWhenNoImplementationExists() {
        // PlainInterface has no associated generated implementation, therefore the method
        // should simply return the supplied type.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(PlainInterface.class);
        assertSame(PlainInterface.class, result);
    }

    @Test
    public void testLoadClassReturnsExistingClassWhenAlreadyPresent() {
        // The dummy metadata reports a class name that already exists (PlainInterface).
        // loadClass should locate it via the parent class loader and return it.
        Class<?> loaded = ConfigMappingLoader.loadClass(PlainInterface.class, new DummyMetadata(PlainInterface.class));
        assertSame(PlainInterface.class, loaded);
    }

    @Test
    public void testGetClassLoaderLockReturnsSameObjectForSameName() {
        Object lock1 = ConfigMappingLoader.getClassLoaderLock("my.test.ClassName");
        Object lock2 = ConfigMappingLoader.getClassLoaderLock("my.test.ClassName");
        assertSame("Locks for the same class name must be identical", lock1, lock2);

        Object lock3 = ConfigMappingLoader.getClassLoaderLock("different.Name");
        assertNotSame("Different class names must produce different lock objects", lock1, lock3);
    }

    /* --------------------------------------------------------------
     * Tests for methods that deliberately throw when the generated
     * implementation is missing. These verify that the error handling
     * path works as expected.
     * -------------------------------------------------------------- */

    @Test(expected = NoSuchMethodError.class)
    public void testConfigMappingNamesThrowsWhenImplementationLacksMethod() {
        // PlainInterface has no generated implementation with a static getNames() method.
        // The loader therefore attempts reflection and receives NoSuchMethodException,
        // which is translated into NoSuchMethodError.
        ConfigMappingLoader.configMappingNames(PlainInterface.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testConfigMappingDefaultsThrowsWhenImplementationLacksMethod() {
        // Same reasoning as above but for getDefaults().
        ConfigMappingLoader.configMappingDefaults(PlainInterface.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testConfigMappingObjectThrowsWhenImplementationLacksConstructor() {
        // The generated implementation class would normally have a constructor
        // taking ConfigMappingContext. Because no such class exists, reflection
        // fails with NoSuchMethodException, which is turned into NoSuchMethodError.
        ConfigMappingLoader.configMappingObject(PlainInterface.class, null);
    }

    /* --------------------------------------------------------------
     * Note:
     * Methods that depend on ConfigMessages.msg (e.g. validateAnnotations)
     * cannot be exercised without a concrete ConfigMessages implementation,
     * which is provided by the SmallRye runtime. Attempting to invoke them
     * would result in a NullPointerException. Therefore they are omitted
     * from this test suite.
     * -------------------------------------------------------------- */
}
