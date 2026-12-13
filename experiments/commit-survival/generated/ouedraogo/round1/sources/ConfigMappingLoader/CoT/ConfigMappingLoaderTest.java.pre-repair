package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* ---------------------------------------------------------------------- */
    /* Helper types used by the tests                                         */
    /* ---------------------------------------------------------------------- */

    /** A plain class without any mapping annotations – the “happy path” input. */
    static class NoAnnotation {
    }

    /** A class annotated with @ConfigMapping – illegal according to the spec. */
    @ConfigMapping(prefix = "test")
    static class ClassWithConfigMapping {
    }

    /** An interface annotated with @ConfigProperties – illegal according to the spec. */
    @ConfigProperties
    interface InterfaceWithConfigProperties {
    }

    /** Simple implementation of ConfigMappingMetadata used for loadClass tests. */
    static class DummyMetadata implements ConfigMappingMetadata {
        private final String className;

        DummyMetadata(String className) {
            this.className = className;
        }

        @Override
        public Class<?> getInterfaceType() {
            return Object.class; // not used in the test
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            return new byte[0]; // empty – not used when the class already exists
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Public API tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getConfigMappingsMetadata_ReturnsEmptyList_ForNonMappingClass() {
        List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(NoAnnotation.class);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getConfigMapping_ReturnsNull_ForNonMappingClass() {
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(NoAnnotation.class);
        assertNull(result);
    }

    @Test
    public void getImplementationClass_ThrowsIllegalArgumentException_ForNonMappingClass() {
        try {
            ConfigMappingLoader.getImplementationClass(NoAnnotation.class);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // The message comes from ConfigMessages.msg.classIsNotAMapping(...)
            assertEquals(ConfigMessages.msg.classIsNotAMapping(NoAnnotation.class).getMessage(), e.getMessage());
        }
    }

    @Test
    public void validateAnnotations_ThrowsWhenClassHasConfigMappingAnnotation() {
        try {
            ConfigMappingLoader.validateAnnotations(ClassWithConfigMapping.class);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            assertEquals(ConfigMessages.msg.mappingAnnotationNotSupportedInClass(ClassWithConfigMapping.class).getMessage(),
                    e.getMessage());
        }
    }

    @Test
    public void validateAnnotations_ThrowsWhenInterfaceHasConfigPropertiesAnnotation() {
        try {
            ConfigMappingLoader.validateAnnotations(InterfaceWithConfigProperties.class);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            assertEquals(ConfigMessages.msg.propertiesAnnotationNotSupportedInInterface(InterfaceWithConfigProperties.class).getMessage(),
                    e.getMessage());
        }
    }

    @Test
    public void validateAnnotations_DoesNotThrow_ForClassWithoutMappingAnnotations() {
        // No exception should be thrown for a plain class
        ConfigMappingLoader.validateAnnotations(NoAnnotation.class);
    }

    /* ---------------------------------------------------------------------- */
    /* Package‑private / private method tests (via reflection)               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void loadClass_ReturnsExistingClass_WhenClassIsAlreadyPresent() throws Exception {
        // Use java.lang.String – it is guaranteed to be already loadable.
        DummyMetadata metadata = new DummyMetadata(String.class.getName());
        Method loadClassMethod = ConfigMappingLoader.class.getDeclaredMethod("loadClass", Class.class, ConfigMappingMetadata.class);
        loadClassMethod.setAccessible(true);
        Class<?> result = (Class<?>) loadClassMethod.invoke(null, NoAnnotation.class, metadata);
        assertEquals(String.class, result);
    }

    @Test
    public void getClassLoaderLock_ReturnsSameObject_ForSameClassName() throws Exception {
        Method lockMethod = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        lockMethod.setAccessible(true);
        Object lock1 = lockMethod.invoke(null, "my.test.Class");
        Object lock2 = lockMethod.invoke(null, "my.test.Class");
        assertSame(lock1, lock2);
    }

    @Test
    public void getConfigMappingClass_ThrowsWhenNullArgument() throws Exception {
        Method method = ConfigMappingLoader.class.getDeclaredMethod("getConfigMappingClass", Class.class);
        method.setAccessible(true);
        try {
            method.invoke(null, new Object[]{null});
            fail("Expected InvocationTargetException wrapping NullPointerException");
        } catch (InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void getConfigMapping_ThrowsWhenNullArgument() {
        try {
            ConfigMappingLoader.getConfigMapping(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void getConfigMappingsMetadata_ThrowsWhenNullArgument() {
        try {
            ConfigMappingLoader.getConfigMappingsMetadata(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void getImplementationClass_ThrowsWhenNullArgument() {
        try {
            ConfigMappingLoader.getImplementationClass(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void configMappingObject_PropagatesConstructorException() throws Exception {
        // Create a dummy interface and a concrete implementation that throws from its constructor.
        // The implementation class name follows the naming convention used in getImplementationClass().
        final Class<?> iface = DummyMappingInterface.class;
        final Class<?> impl = DummyMappingImpl.class; // already compiled with the expected name

        // Ensure the implementation class is loadable via the CACHE mechanism.
        // No need to invoke the private method; we directly call configMappingObject via reflection.
        Method method = ConfigMappingLoader.class.getDeclaredMethod("configMappingObject", Class.class, ConfigMappingContext.class);
        method.setAccessible(true);
        ConfigMappingContext dummyContext = null; // constructor does not use it

        try {
            method.invoke(null, iface, dummyContext);
            fail("Expected InvocationTargetException wrapping RuntimeException");
        } catch (InvocationTargetException ite) {
            // The implementation constructor throws a RuntimeException deliberately.
            assertTrue(ite.getCause() instanceof RuntimeException);
            assertEquals("constructor failure", ite.getCause().getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // Helper types for the configMappingObject test
    // -----------------------------------------------------------------------

    /** Dummy mapping interface used only to satisfy the generic signature. */
    interface DummyMappingInterface extends ConfigMappingObject {
    }

    /**
     * Implementation class whose name matches the convention:
     *  DummyMappingInterface + hashCode + "Impl"
     * The static block computes the name at compile time.
     */
    public static final class DummyMappingInterface
            implements ConfigMappingObject {
        // No content – only existence matters.
    }

    /**
     * The implementation class that the loader will try to instantiate.
     * Its name follows the pattern required by ConfigMappingLoader#getImplementationClass.
     */
    public static final class DummyMappingInterface
            + DummyMappingInterface.class.getName().hashCode() + "Impl"
            extends DummyMappingInterface {
        public DummyMappingInterface(ConfigMappingContext ctx) {
            throw new RuntimeException("constructor failure");
        }
    }

    /* ---------------------------------------------------------------------- */
    /* End of test class                                                     */
    /* ---------------------------------------------------------------------- */
}
