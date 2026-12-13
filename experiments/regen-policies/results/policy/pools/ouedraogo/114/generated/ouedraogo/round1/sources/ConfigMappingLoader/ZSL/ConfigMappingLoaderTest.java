package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive tests for {@link ConfigMappingLoader}.
 *
 * The tests focus on the public and package‑private static methods that can be exercised
 * without needing the full SmallRye Config runtime.  All interactions are performed
 * through reflection where necessary (private methods) and with real classes/annotations
 * defined inside the test file – no mocking of SmallRye Config internal types is performed.
 */
public class ConfigMappingLoaderTest {

    /* --------------------------------------------------------------------- */
    /* Helper types used by the tests                                           */
    /* --------------------------------------------------------------------- */

    // a class (not interface) annotated with @ConfigMapping – should trigger validation error
    @ConfigMapping
    public static class AnnotatedClass {
    }

    // an interface annotated with @ConfigProperties – should trigger validation error
    @ConfigProperties
    public interface AnnotatedInterface {
    }

    // a plain interface that is NOT a config mapping – used for getImplementationClass negative test
    public interface PlainInterface {
    }

    // a plain class (no annotation) – used for getImplementationClass negative test as well
    public static class PlainClass {
    }

    /**
     * Utility to invoke a private static method on {@link ConfigMappingLoader}.
     *
     * @param name   method name
     * @param paramTypes parameter types
     * @param args   arguments
     * @return result of the method invocation
     * @throws Exception if reflection fails
     */
    private static Object invokePrivateStatic(String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = ConfigMappingLoader.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(null, args);
    }

    /* --------------------------------------------------------------------- */
    /* 1. validateAnnotations – error when @ConfigMapping is on a class          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValidateAnnotationsRejectsConfigMappingOnClass() throws Exception {
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            invokePrivateStatic("validateAnnotations", new Class<?>[]{Class.class}, AnnotatedClass.class);
        });

        // the message must come from ConfigMessages.msg.mappingAnnotationNotSupportedInClass(...)
        String expectedPart = ConfigMessages.msg.mappingAnnotationNotSupportedInClass(AnnotatedClass.class).getMessage();
        assertEquals(expectedPart, thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    /* 2. validateAnnotations – error when @ConfigProperties is on an interface */
    /* --------------------------------------------------------------------- */
    @Test
    public void testValidateAnnotationsRejectsConfigPropertiesOnInterface() throws Exception {
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> {
            invokePrivateStatic("validateAnnotations", new Class<?>[]{Class.class}, AnnotatedInterface.class);
        });

        String expectedPart = ConfigMessages.msg.propertiesAnnotationNotSupportedInInterface(AnnotatedInterface.class).getMessage();
        assertEquals(expectedPart, thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    /* 3. getImplementationClass – throws when the supplied type is not a mapping */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetImplementationClassThrowsWhenNotMappingInterface() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            ConfigMappingLoader.getImplementationClass(PlainInterface.class);
        });

        String expected = ConfigMessages.msg.classIsNotAMapping(PlainInterface.class).getMessage();
        assertEquals(expected, thrown.getMessage());
    }

    @Test
    public void testGetImplementationClassThrowsWhenNotMappingClass() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            ConfigMappingLoader.getImplementationClass(PlainClass.class);
        });

        String expected = ConfigMessages.msg.classIsNotAMapping(PlainClass.class).getMessage();
        assertEquals(expected, thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    /* 4. configMappingNames – NoSuchMethodError when implementation lacks getNames */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConfigMappingNamesThrowsNoSuchMethodErrorIfImplementationLacksMethod() throws Exception {
        // PlainInterface is not a mapping, so the loader will try to resolve an implementation class
        // and eventually fail because the generated (or fallback) class does not contain a static getNames().
        // The exact class generation is not required – the reflective call will raise NoSuchMethodError.
        NoSuchMethodError error = assertThrows(NoSuchMethodError.class, () -> {
            invokePrivateStatic("configMappingNames", new Class<?>[]{Class.class}, PlainInterface.class);
        });

        // The error message should contain the name of the missing method
        assertTrue(error.getMessage().contains("getNames"));
    }

    /* --------------------------------------------------------------------- */
    /* 5. configMappingDefaults – NoSuchMethodError when implementation lacks getDefaults */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConfigMappingDefaultsThrowsNoSuchMethodErrorIfImplementationLacksMethod() throws Exception {
        NoSuchMethodError error = assertThrows(NoSuchMethodError.class, () -> {
            invokePrivateStatic("configMappingDefaults", new Class<?>[]{Class.class}, PlainInterface.class);
        });

        assertTrue(error.getMessage().contains("getDefaults"));
    }

    /* --------------------------------------------------------------------- */
    /* 6. configMappingObject – NoSuchMethodError when implementation lacks required constructor */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConfigMappingObjectThrowsNoSuchMethodErrorIfConstructorMissing() throws Exception {
        // Create a minimal ConfigMappingContext – the actual context is never used because
        // the reflective call fails before the constructor is looked up.
        ConfigMappingContext dummyContext = new ConfigMappingContext(null, Collections.emptyMap());

        NoSuchMethodError error = assertThrows(NoSuchMethodError.class, () -> {
            invokePrivateStatic("configMappingObject",
                    new Class<?>[]{Class.class, ConfigMappingContext.class},
                    PlainInterface.class, dummyContext);
        });

        assertTrue(error.getMessage().contains("<init>"));
    }

    /* --------------------------------------------------------------------- */
    /* 7. loadClass – ensure that class‑loader lock objects are cached and reused */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClassLoaderLockObjectsAreSingletonPerClassName() throws Exception {
        // Access the private static method getClassLoaderLock via reflection
        Method lockMethod = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        lockMethod.setAccessible(true);

        Object lock1 = lockMethod.invoke(null, "com.example.Foo");
        Object lock2 = lockMethod.invoke(null, "com.example.Foo");
        Object lock3 = lockMethod.invoke(null, "com.example.Bar");

        // Same class name → same lock instance
        assertSame("Locks for the same class name must be identical", lock1, lock2);
        // Different class name → different lock instance
        assertNotSame("Locks for different class names must differ", lock1, lock3);
    }

    /* --------------------------------------------------------------------- */
    /* 8. getConfigMappingsMetadata – returns empty list for non‑mapping types */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigMappingsMetadataReturnsEmptyForNonMapping() {
        // PlainInterface is not a ConfigMapping; the method should return an immutable empty list.
        var result = ConfigMappingLoader.getConfigMappingsMetadata(PlainInterface.class);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 9. getConfigMapping – returns null for non‑mapping types */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigMappingReturnsNullForNonMapping() {
        var result = ConfigMappingLoader.getConfigMapping(PlainInterface.class);
        assertNull("Non‑mapping interface should yield null ConfigMappingInterface", result);
    }

    /* --------------------------------------------------------------------- */
    /* 10. getConfigMappingClass – returns the original class when no mapping class exists */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetConfigMappingClassReturnsOriginalWhenNoMappingClass() {
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(PlainInterface.class);
        assertEquals(PlainInterface.class, result);
    }

    /* --------------------------------------------------------------------- */
    /* 11. ConfigMappingClass – generateInterfaceName throws IllegalArgumentException for invalid class */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConfigMappingClassGenerateInterfaceNameRejectsInvalidTypes() throws Exception {
        // Use reflection to call the private static generateInterfaceName method.
        Method genMethod = ConfigMappingClass.class.getDeclaredMethod("generateInterfaceName", Class.class);
        genMethod.setAccessible(true);

        // Passing an interface (which is illegal for ConfigMappingClass) should cause IllegalArgumentException.
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            genMethod.invoke(null, PlainInterface.class);
        });
        // The message is not defined by the implementation; we just assert the exception type.
    }

    /* --------------------------------------------------------------------- */
    /* 12. ConfigMappingClass – getClassBytes returns non‑null byte array for a concrete class */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConfigMappingClassGetClassBytesProvidesBytecode() {
        // ConfigMappingClass works only for concrete (non‑abstract, non‑interface) classes.
        // We'll use a simple concrete class defined in this test file.
        class ConcreteClass {
        }

        ConfigMappingClass cmc = new ConfigMappingClass(ConcreteClass.class);
        byte[] bytes = cmc.getClassBytes();

        assertNotNull("Generated class bytes must not be null", bytes);
        assertTrue("Generated class bytes must contain at least one byte", bytes.length > 0);
    }
}
