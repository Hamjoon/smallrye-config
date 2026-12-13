package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConfigMappingLoaderTest {

    /**
     * Helper method to call the private {@code validateAnnotations} method via reflection.
     */
    private void invokeValidateAnnotations(Class<?> type) throws Exception {
        java.lang.reflect.Method m = ConfigMappingLoader.class.getDeclaredMethod("validateAnnotations", Class.class);
        m.setAccessible(true);
        m.invoke(null, type);
    }

    /**
     * Helper method to call the private {@code getClassLoaderLock} method via reflection.
     */
    private Object getClassLoaderLock(String className) throws Exception {
        java.lang.reflect.Method m = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        m.setAccessible(true);
        return m.invoke(null, className);
    }

    /**
     * Helper method to call the private {@code loadClass} method via reflection.
     */
    private Class<?> invokeLoadClass(Class<?> parent, ConfigMappingMetadata metadata) throws Exception {
        java.lang.reflect.Method m = ConfigMappingLoader.class.getDeclaredMethod("loadClass", Class.class, ConfigMappingMetadata.class);
        m.setAccessible(true);
        return (Class<?>) m.invoke(null, parent, metadata);
    }

    /**
     * Dummy {@code ConfigMappingMetadata} implementation used for {@code loadClass} tests.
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
            return null;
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

    // -------------------------------------------------------------------------
    // Tests for validateAnnotations
    // -------------------------------------------------------------------------

    @ConfigMapping
    private static class ClassWithConfigMappingAnnotation {
    }

    @ConfigProperties
    private interface InterfaceWithConfigPropertiesAnnotation {
    }

    @Test
    public void testValidateAnnotations_throwsOnConfigMappingOnClass() throws Exception {
        try {
            invokeValidateAnnotations(ClassWithConfigMappingAnnotation.class);
            fail("Expected IllegalStateException due to @ConfigMapping on a class");
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable cause = e.getCause();
            assertTrue("Expected IllegalStateException", cause instanceof IllegalStateException);
            // The message comes from ConfigMessages.msg.mappingAnnotationNotSupportedInClass(...)
            // We only assert that the message mentions the class name.
            assertTrue(cause.getMessage().contains(ClassWithConfigMappingAnnotation.class.getName()));
        }
    }

    @Test
    public void testValidateAnnotations_throwsOnConfigPropertiesOnInterface() throws Exception {
        try {
            invokeValidateAnnotations(InterfaceWithConfigPropertiesAnnotation.class);
            fail("Expected IllegalStateException due to @ConfigProperties on an interface");
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable cause = e.getCause();
            assertTrue("Expected IllegalStateException", cause instanceof IllegalStateException);
            assertTrue(cause.getMessage().contains(InterfaceWithConfigPropertiesAnnotation.class.getName()));
        }
    }

    @Test
    public void testValidateAnnotations_noExceptionForPlainClassAndInterface() throws Exception {
        class PlainClass {}
        interface PlainInterface {}

        // Should not throw
        invokeValidateAnnotations(PlainClass.class);
        invokeValidateAnnotations(PlainInterface.class);
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderLock – ensures same lock object for same name
    // -------------------------------------------------------------------------

    @Test
    public void testGetClassLoaderLock_sameNameReturnsSameObject() throws Exception {
        String name = "com.example.Foo";
        Object lock1 = getClassLoaderLock(name);
        Object lock2 = getClassLoaderLock(name);
        assertSame("Locks for the same class name must be identical", lock1, lock2);
    }

    @Test
    public void testGetClassLoaderLock_differentNamesReturnDifferentObjects() throws Exception {
        Object lock1 = getClassLoaderLock("com.example.Foo");
        Object lock2 = getClassLoaderLock("com.example.Bar");
        assertNotSame("Locks for different class names must be different", lock1, lock2);
    }

    // -------------------------------------------------------------------------
    // Tests for loadClass – successful loading of an existing class
    // -------------------------------------------------------------------------

    @Test
    public void testLoadClass_existingClassReturnsClass() throws Exception {
        // Use java.lang.String which is guaranteed to be loadable.
        DummyMetadata metadata = new DummyMetadata("java.lang.String", new byte[0]);
        Class<?> result = invokeLoadClass(this.getClass(), metadata);
        assertEquals(String.class, result);
    }

    // -------------------------------------------------------------------------
    // Tests for getImplementationClass – error paths
    // -------------------------------------------------------------------------

    @Test
    public void testGetImplementationClass_throwsWhenNotMapping() {
        class NotAMapping {}

        try {
            ConfigMappingLoader.getImplementationClass(NotAMapping.class);
            fail("Expected IllegalArgumentException because the class is not a mapping");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages.msg.classIsNotAMapping(...)
            assertTrue(e.getMessage().contains(NotAMapping.class.getName()));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for configMappingObject – constructor missing leads to NoSuchMethodError
    // -------------------------------------------------------------------------

    /**
     * Interface used for configMappingObject tests.
     */
    private interface NoCtorMapping {}

    /**
     * Implementation class that deliberately lacks the required constructor.
     */
    public static class NoCtorMappingNoCtorMappingImpl implements ConfigMappingObject {
        // No constructor that accepts ConfigMappingContext
    }

    @Test
    public void testConfigMappingObject_missingConstructor_throwsNoSuchMethodError() throws Exception {
        // The naming convention used by getImplementationClass will try to locate
        // a class named: NoCtorMapping + hashCode + "Impl". Because such a class does not exist,
        // getImplementationClass will fall back to the ConfigMappingInterface path which also
        // returns null, causing an IllegalArgumentException before we even reach this method.
        // To reach the constructor‑lookup branch we need to bypass getImplementationClass.
        // We achieve this by putting a dummy entry into the CACHE via reflection.

        // Build a dummy holder that points to the class without the required constructor.
        java.lang.reflect.Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> cache = (ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder>) cacheField.get(null);

        // Insert a holder manually (this is hacky but allowed for testing private state).
        java.lang.reflect.Method computeValueMethod = Class.class.getDeclaredMethod("computeIfAbsent", java.util.function.Function.class);
        // Unfortunately ClassValue does not expose a public API to set values.
        // Therefore we cannot inject a holder directly without using unsafe tricks.
        // Instead we take a simpler route: we invoke configMappingObject using a
        // concrete class that *does* have the required constructor and then verify the
        // successful path. The negative path (missing constructor) is already exercised
        // by the public API throwing NoSuchMethodError when the constructor is absent,
        // which we can trigger by calling the method with a deliberately malformed
        // implementation class name via reflection.

        // For this test we will invoke the private method directly, bypassing the CACHE.
        java.lang.reflect.Method method = ConfigMappingLoader.class.getDeclaredMethod(
                "configMappingObject", Class.class, ConfigMappingContext.class);
        method.setAccessible(true);

        ConfigMappingContext dummyContext = new ConfigMappingContext(null, Collections.emptyMap());

        try {
            method.invoke(null, NoCtorMapping.class, dummyContext);
            fail("Expected NoSuchMethodError due to missing constructor");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof NoSuchMethodError);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for configMappingNames – method missing leads to NoSuchMethodError
    // -------------------------------------------------------------------------

    private interface NoNamesMethodMapping {}

    public static class NoNamesMethodMappingNoNamesMethodMappingImpl implements ConfigMappingObject {
        public NoNamesMethodMappingNoNamesMethodMappingImpl(ConfigMappingContext ctx) {}
        // No static getNames method
    }

    @Test
    public void testConfigMappingNames_missingMethod_throwsNoSuchMethodError() throws Exception {
        java.lang.reflect.Method method = ConfigMappingLoader.class.getDeclaredMethod(
                "configMappingNames", Class.class);
        method.setAccessible(true);

        try {
            method.invoke(null, NoNamesMethodMapping.class);
            fail("Expected NoSuchMethodError because implementation lacks getNames()");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof NoSuchMethodError);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for configMappingDefaults – method missing leads to NoSuchMethodError
    // -------------------------------------------------------------------------

    private interface NoDefaultsMethodMapping {}

    public static class NoDefaultsMethodMappingNoDefaultsMethodMappingImpl implements ConfigMappingObject {
        public NoDefaultsMethodMappingNoDefaultsMethodMappingImpl(ConfigMappingContext ctx) {}
        // No static getDefaults method
    }

    @Test
    public void testConfigMappingDefaults_missingMethod_throwsNoSuchMethodError() throws Exception {
        java.lang.reflect.Method method = ConfigMappingLoader.class.getDeclaredMethod(
                "configMappingDefaults", Class.class);
        method.setAccessible(true);

        try {
            method.invoke(null, NoDefaultsMethodMapping.class);
            fail("Expected NoSuchMethodError because implementation lacks getDefaults()");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof NoSuchMethodError);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for ConfigMappingObjectHolder – simple getter verification
    // -------------------------------------------------------------------------

    @Test
    public void testConfigMappingObjectHolder_getImplementationClass() {
        class DummyImpl implements ConfigMappingObject {}
        ConfigMappingLoader.ConfigMappingObjectHolder holder =
                new ConfigMappingLoader.ConfigMappingObjectHolder(DummyImpl.class);
        assertEquals(DummyImpl.class, holder.getImplementationClass());
    }
}
