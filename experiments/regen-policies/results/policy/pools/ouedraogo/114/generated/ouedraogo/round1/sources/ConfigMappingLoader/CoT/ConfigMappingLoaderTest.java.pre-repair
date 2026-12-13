package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* -------------------------------------------------
     *  1.  Public method signatures extracted from ConfigMappingLoader
     * -------------------------------------------------
     *
     * public static List<ConfigMappingMetadata> getConfigMappingsMetadata(final Class<?> type)
     * public static ConfigMappingInterface getConfigMapping(final Class<?> type)
     * public static <T> Class<? extends ConfigMappingObject> getImplementationClass(final Class<T> type)
     *
     */

    /* -------------------------------------------------
     *  2.  Basic test cases for the public methods
     * -------------------------------------------------
     */

    @Test
    public void testGetConfigMappingsMetadataWithNonMappingClassReturnsEmptyList() {
        // Plain class – not a config‑mapping interface nor a @ConfigMapping class
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(String.class);
        assertNotNull(metadata);
        assertTrue(metadata.isEmpty());
    }

    @Test
    public void testGetConfigMappingReturnsNullForNonMappingClass() {
        // The method delegates to ConfigMappingInterface.getConfigurationInterface,
        // which returns null for classes that are not config‑mapping interfaces.
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(Integer.class);
        assertNull(result);
    }

    @Test
    public void testGetImplementationClassThrowsWhenClassIsNotMapping() {
        try {
            ConfigMappingLoader.getImplementationClass(String.class);
            fail("Expected IllegalStateException because String is not a config‑mapping");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.msg.classIsNotAMapping(type)
            // We only verify the exception type – the exact message is library‑specific.
            assertEquals(IllegalStateException.class, e.getClass());
        }
    }

    /* -------------------------------------------------
     *  3.  Edge‑case and exception handling tests (non‑public methods via reflection)
     * -------------------------------------------------
     */

    /**
     * validateAnnotations should reject:
     *   • a class (not an interface) annotated with @ConfigMapping
     *   • an interface annotated with @ConfigProperties
     */
    @Test
    public void testValidateAnnotationsRejectsInvalidAnnotations() throws Exception {
        // 3a – class annotated with @ConfigMapping
        Class<?> classWithMapping = ClassWithConfigMapping.class;
        Method validateMethod = ConfigMappingLoader.class.getDeclaredMethod("validateAnnotations", Class.class);
        validateMethod.setAccessible(true);
        try {
            validateMethod.invoke(null, classWithMapping);
            fail("Expected IllegalStateException for @ConfigMapping on a class");
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof IllegalStateException);
            // The exact message is supplied by ConfigMessages.msg.mappingAnnotationNotSupportedInClass
        }

        // 3b – interface annotated with @ConfigProperties
        Class<?> interfaceWithProperties = InterfaceWithConfigProperties.class;
        try {
            validateMethod.invoke(null, interfaceWithProperties);
            fail("Expected IllegalStateException for @ConfigProperties on an interface");
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof IllegalStateException);
            // The exact message is supplied by ConfigMessages.msg.propertiesAnnotationNotSupportedInInterface
        }
    }

    /**
     * getClassLoaderLock must return the same lock object for the same class name,
     * and a different object for a different name.
     */
    @Test
    public void testGetClassLoaderLockConsistency() throws Exception {
        Method lockMethod = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        lockMethod.setAccessible(true);

        Object lock1 = lockMethod.invoke(null, "com.example.Foo");
        Object lock2 = lockMethod.invoke(null, "com.example.Foo");
        Object lock3 = lockMethod.invoke(null, "com.example.Bar");

        assertSame("Locks for the same class name must be identical", lock1, lock2);
        assertNotSame("Locks for different class names must be different", lock1, lock3);
    }

    /* -------------------------------------------------
     *  4.  Helper classes used in the tests
     * -------------------------------------------------
     */

    // Dummy class annotated with @ConfigMapping – should trigger validation failure
    @ConfigMapping
    private static final class ClassWithConfigMapping {
    }

    // Dummy interface annotated with @ConfigProperties – should trigger validation failure
    @ConfigProperties
    private interface InterfaceWithConfigProperties {
    }
}
