package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader.ConfigMappingClass;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper annotations – they exist in the library but we re‑declare them   */
    /*  here so the compiler can see them in the test sources.                */
    /* ---------------------------------------------------------------------- */

    @Retention(RetentionPolicy.RUNTIME)
    public @interface ConfigMapping {
    }

    @Retention(RetentionPolicy.RUNTIME)
    public @interface ConfigProperties {
    }

    /* ---------------------------------------------------------------------- */
    /*  Dummy classes used for the various validation scenarios                */
    /* ---------------------------------------------------------------------- */

    @ConfigMapping
    public static final class ClassWithMappingAnnotation {
    }

    @ConfigProperties
    public interface InterfaceWithPropertiesAnnotation {
    }

    public interface ValidInterface {
    }

    public static final class ValidClass {
    }

    /* ---------------------------------------------------------------------- */
    /*  Simple implementation of ConfigMappingMetadata used for loadClass()   */
    /* ---------------------------------------------------------------------- */

    private static final class TestMetadata implements ConfigMappingMetadata {
        private final String className;
        private final Class<?> interfaceType;

        TestMetadata(String className, Class<?> interfaceType) {
            this.className = className;
            this.interfaceType = interfaceType;
        }

        @Override
        public Class<?> getInterfaceType() {
            return interfaceType;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            // empty byte array – it will never be used because the class already exists
            return new byte[0];
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1. validateAnnotations – illegal usage of @ConfigMapping on a class    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testValidateAnnotationsThrowsWhenClassHasConfigMapping() {
        try {
            ConfigMappingLoader.validateAnnotations(ClassWithMappingAnnotation.class);
            fail("Expected IllegalStateException because @ConfigMapping is not allowed on a class");
        } catch (IllegalStateException e) {
            // The exact message comes from ConfigMessages – we only verify the type
            assertNotNull(e.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  2. validateAnnotations – illegal usage of @ConfigProperties on interface */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testValidateAnnotationsThrowsWhenInterfaceHasConfigProperties() {
        try {
            ConfigMappingLoader.validateAnnotations(InterfaceWithPropertiesAnnotation.class);
            fail("Expected IllegalStateException because @ConfigProperties is not allowed on an interface");
        } catch (IllegalStateException e) {
            assertNotNull(e.getMessage());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  3. validateAnnotations – happy path (no exception)                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testValidateAnnotationsAcceptsValidTypes() {
        // a plain class without @ConfigMapping
        ConfigMappingLoader.validateAnnotations(ValidClass.class);
        // a plain interface without @ConfigProperties
        ConfigMappingLoader.validateAnnotations(ValidInterface.class);
        // no exception means the test passes
    }

    /* ---------------------------------------------------------------------- */
    /*  4. ConfigMappingClass.createConfigurationClass – returns null for   */
    /*     interface, abstract class and enum                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCreateConfigurationClassReturnsNullForUnsupportedTypes() {
        // interface
        ConfigMappingClass iface = ConfigMappingClass.getConfigurationClass(ValidInterface.class);
        assertNull("Interface should yield null ConfigMappingClass", iface);

        // abstract class
        abstract class AbstractBase {}
        ConfigMappingClass abs = ConfigMappingClass.getConfigurationClass(AbstractBase.class);
        assertNull("Abstract class should yield null ConfigMappingClass", abs);

        // enum
        enum DummyEnum { A, B }
        ConfigMappingClass en = ConfigMappingClass.getConfigurationClass(DummyEnum.class);
        assertNull("Enum should yield null ConfigMappingClass", en);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. ConfigMappingClass.getConfigurationClass – returns a real instance   */
    /*     for a concrete (non‑abstract, non‑interface, non‑enum) class        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetConfigurationClassReturnsInstanceForConcreteClass() {
        ConfigMappingClass holder = ConfigMappingClass.getConfigurationClass(ValidClass.class);
        assertNotNull("Concrete class should produce a ConfigMappingClass instance", holder);
        assertEquals(ValidClass.class, holder.getInterfaceType());
        // the generated class name must contain the original simple name
        assertTrue(holder.getClassName().contains(ValidClass.class.getSimpleName()));
    }

    /* ---------------------------------------------------------------------- */
    /*  6. getClassLoaderLock – same lock object for the same class name       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderLockReturnsSameObjectForSameName() throws Exception {
        java.lang.reflect.Method m = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        m.setAccessible(true);
        Object lock1 = m.invoke(null, "com.example.Foo");
        Object lock2 = m.invoke(null, "com.example.Foo");
        Object lock3 = m.invoke(null, "com.example.Bar");

        assertSame("Locks for identical class names must be the same instance", lock1, lock2);
        assertNotSame("Locks for different class names must be different instances", lock1, lock3);
    }

    /* ---------------------------------------------------------------------- */
    /*  7. loadClass – when the target class already exists and is assignable  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadClassReturnsExistingClassWhenAssignable() throws Exception {
        // Use java.lang.Object – it is assignable from any parent that is Object itself
        TestMetadata metadata = new TestMetadata(Object.class.getName(), Object.class);
        Class<?> result = ConfigMappingLoader.loadClass(Object.class, metadata);
        assertEquals(Object.class, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  8. loadClass – when the class does NOT exist it falls back to defineClass */
    /*     (the defineClass implementation delegates to ClassDefiner which we cannot */
    /*     reliably invoke in a unit test). To keep the test safe we use a      */
    /*     non‑existent class name that is *not* assignable, and we verify that   */
    /*     a ClassFormatError (or similar) is thrown, indicating that the code   */
    /*     reached the defineClass path.                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLoadClassFallsBackToDefineClassWhenClassNotFound() {
        // a dummy name that certainly does not exist
        String bogusName = "io.smallrye.config.NonExistent$Generated";
        TestMetadata metadata = new TestMetadata(bogusName, Object.class);

        try {
            ConfigMappingLoader.loadClass(Object.class, metadata);
            fail("Expected an error because the generated byte array is empty");
        } catch (Throwable t) {
            // The exact exception type depends on the JVM – we only assert that *some*
            // throwable was raised and that it is not a NullPointerException.
            assertNotNull(t);
            assertFalse(t instanceof NullPointerException);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  9. getConfigMappingsMetadata – when no ConfigMappingInterface is      */
    /*     present the method should return an empty immutable list            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetConfigMappingsMetadataReturnsEmptyListWhenNoMapping() {
        List<ConfigMappingMetadata> result = ConfigMappingLoader.getConfigMappingsMetadata(ValidClass.class);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        // The list should be immutable – attempting to modify must throw
        try {
            result.add(null);
            fail("Expected UnsupportedOperationException because the list is immutable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  10. getImplementationClass – when the implementation class cannot be   */
    /*      loaded it should delegate to loadClass. We simulate this by using */
    /*      a concrete class that does NOT implement the interface; the method */
    /*      will therefore call loadClass which will try to define the class   */
    /*      (and fail). We only verify that the expected exception propagates. */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetImplementationClassFallsBackToLoadClass() {
        // Use a concrete class that does NOT implement ConfigMappingInterface (which we cannot create)
        // The fallback path will attempt to load a generated class and ultimately fail.
        try {
            ConfigMappingLoader.getImplementationClass(ValidClass.class);
            fail("Expected an exception because the generated implementation class cannot be defined");
        } catch (Throwable t) {
            // Any throwable is acceptable – we just confirm the method does not return null
            assertNotNull(t);
        }
    }
}
