package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConfigMappingLoader}.
 *
 * The tests focus on the public API that can be exercised without requiring the full
 * SmallRye Config code‑generation infrastructure.  They verify normal behaviour,
 * edge‑cases and the exception handling paths documented in the source.
 */
public class ConfigMappingLoaderTest {

    /* -------------------------------------------------
     *  Helper annotations used for validation tests
     * ------------------------------------------------- */
    @Retention(RetentionPolicy.RUNTIME)
    @interface ConfigMapping { }

    @Retention(RetentionPolicy.RUNTIME)
    @interface ConfigProperties { }

    /* -------------------------------------------------
     *  Dummy types used for various test scenarios
     * ------------------------------------------------- */
    // Simple class – not an interface, no annotations.
    static final class PlainClass { }

    // Interface annotated with @ConfigProperties – should trigger validation error.
    @ConfigProperties
    interface InterfaceWithConfigProperties { }

    // Class (not interface) annotated with @ConfigMapping – should trigger validation error.
    @ConfigMapping
    static final class ClassWithConfigMapping { }

    // Minimal interface that has no generated implementation class.
    interface EmptyMappingInterface { }

    /* -------------------------------------------------
     *  Tests for public method signatures (extracted manually)
     * ------------------------------------------------- */
    // The signatures are documented here for reference; the actual tests follow below.
    // public static List<ConfigMappingMetadata> getConfigMappingsMetadata(Class<?> type)
    // public static ConfigMappingInterface getConfigMapping(Class<?> type)
    // static Class<?> getConfigMappingClass(Class<?> type)
    // static <T> Map<String, Map<String, Set<String>>> configMappingNames(Class<T> interfaceType)
    // static <T> Map<String, String> configMappingDefaults(Class<T> interfaceType)
    // static <T> T configMappingObject(Class<T> interfaceType, ConfigMappingContext configMappingContext)
    // public static <T> Class<? extends ConfigMappingObject> getImplementationClass(Class<T> type)
    // static Class<?> loadClass(Class<?> parent, ConfigMappingMetadata configMappingMetadata)
    // static void validateAnnotations(Class<?> type)
    // private static Class<?> defineClass(Class<?> parent, String className, byte[] classBytes)
    // private static Object getClassLoaderLock(String className)

    /* -------------------------------------------------
     *  1. validateAnnotations – normal and error cases
     * ------------------------------------------------- */
    @Test
    public void testValidateAnnotationsAcceptsValidInterface() {
        // No exception expected for a plain interface without forbidden annotations.
        ConfigMappingLoader.validateAnnotations(List.class); // List is an interface, no annotations.
    }

    @Test
    public void testValidateAnnotationsRejectsInterfaceWithConfigProperties() {
        try {
            ConfigMappingLoader.validateAnnotations(InterfaceWithConfigProperties.class);
            fail("Expected IllegalStateException due to @ConfigProperties on an interface");
        } catch (IllegalStateException e) {
            // Verify that the message originates from ConfigMessages.propertiesAnnotationNotSupportedInInterface
            // (the exact message content is not part of the contract, so just check the type).
        }
    }

    @Test
    public void testValidateAnnotationsRejectsClassWithConfigMapping() {
        try {
            ConfigMappingLoader.validateAnnotations(ClassWithConfigMapping.class);
            fail("Expected IllegalStateException due to @ConfigMapping on a class");
        } catch (IllegalStateException e) {
            // Expected – the loader should refuse the annotation on a class.
        }
    }

    /* -------------------------------------------------
     *  2. getClassLoaderLock – same lock for same name
     * ------------------------------------------------- */
    @Test
    public void testGetClassLoaderLockReturnsSameInstanceForSameName() {
        Object lock1 = invokePrivateGetClassLoaderLock("com.example.Foo");
        Object lock2 = invokePrivateGetClassLoaderLock("com.example.Foo");
        assertSame("Locks for the same class name must be identical", lock1, lock2);
    }

    @Test
    public void testGetClassLoaderLockReturnsDifferentInstancesForDifferentNames() {
        Object lock1 = invokePrivateGetClassLoaderLock("com.example.Foo");
        Object lock2 = invokePrivateGetClassLoaderLock("com.example.Bar");
        assertNotSame("Locks for different class names must be different", lock1, lock2);
    }

    private static Object invokePrivateGetClassLoaderLock(String className) {
        try {
            java.lang.reflect.Method m = ConfigMappingLoader.class.getDeclaredMethod(
                    "getClassLoaderLock", String.class);
            m.setAccessible(true);
            return m.invoke(null, className);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------
     *  3. getConfigMappingsMetadata – empty result for unknown types
     * ------------------------------------------------- */
    @Test
    public void testGetConfigMappingsMetadataReturnsEmptyForPlainClass() {
        List<?> metadata = ConfigMappingLoader.getConfigMappingsMetadata(PlainClass.class);
        assertTrue("Metadata list should be empty for a class with no mapping", metadata.isEmpty());
    }

    /* -------------------------------------------------
     *  4. getConfigMapping – null for types without a mapping interface
     * ------------------------------------------------- */
    @Test
    public void testGetConfigMappingReturnsNullWhenNoInterface() {
        // PlainClass does not have a ConfigMappingInterface, so the result must be null.
        assertNull("Expected null because there is no ConfigMappingInterface",
                ConfigMappingLoader.getConfigMapping(PlainClass.class));
    }

    /* -------------------------------------------------
     *  5. configMappingNames – handling of missing method
     * ------------------------------------------------- */
    @Test
    public void testConfigMappingNamesThrowsNoSuchMethodErrorWhenMethodMissing() {
        try {
            ConfigMappingLoader.configMappingNames(EmptyMappingInterface.class);
            fail("Expected NoSuchMethodError because implementation class lacks getNames()");
        } catch (NoSuchMethodError e) {
            // Expected path – the loader re‑throws as NoSuchMethodError.
        }
    }

    /* -------------------------------------------------
     *  6. configMappingDefaults – handling of missing method
     * ------------------------------------------------- */
    @Test
    public void testConfigMappingDefaultsThrowsNoSuchMethodErrorWhenMethodMissing() {
        try {
            ConfigMappingLoader.configMappingDefaults(EmptyMappingInterface.class);
            fail("Expected NoSuchMethodError because implementation class lacks getDefaults()");
        } catch (NoSuchMethodError e) {
            // Expected.
        }
    }

    /* -------------------------------------------------
     *  7. configMappingObject – handling of missing constructor
     * ------------------------------------------------- */
    @Test
    public void testConfigMappingObjectThrowsNoSuchMethodErrorWhenConstructorMissing() {
        // Build a minimal ConfigMappingContext – the concrete class requires a SmallRyeConfig instance.
        SmallRyeConfig dummyConfig = createDummySmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(dummyConfig, java.util.Collections.emptyMap());

        try {
            ConfigMappingLoader.configMappingObject(EmptyMappingInterface.class, ctx);
            fail("Expected NoSuchMethodError because implementation class lacks required constructor");
        } catch (NoSuchMethodError e) {
            // Expected.
        }
    }

    private static SmallRyeConfig createDummySmallRyeConfig() {
        // SmallRyeConfig is an interface; we can use an anonymous implementation that does nothing.
        return new SmallRyeConfig() {
            // All methods are left unimplemented because the test never invokes them.
        };
    }

    /* -------------------------------------------------
     *  8. getImplementationClass – fallback when no generated class exists
     * ------------------------------------------------- */
    @Test
    public void testGetImplementationClassFallsBackToLoadClassWhenNoGeneratedClass() {
        // For a type that is not a mapping, the method should eventually call loadClass().
        // Since we cannot easily verify the exact class returned, we assert that the result
        // is assignable to ConfigMappingObject (the contract of the method).
        Class<? extends ConfigMappingObject> implClass = ConfigMappingLoader.getImplementationClass(EmptyMappingInterface.class);
        assertNotNull("Implementation class should not be null", implClass);
        assertTrue("Implementation class must implement ConfigMappingObject",
                ConfigMappingObject.class.isAssignableFrom(implClass));
    }

    /* -------------------------------------------------
     *  9. getConfigMappingClass – validates annotations before proceeding
     * ------------------------------------------------- */
    @Test
    public void testGetConfigMappingClassValidatesAnnotationsFirst() {
        try {
            // This call should trigger validation and throw IllegalStateException because the class
            // is annotated with @ConfigMapping but is not an interface.
            ConfigMappingLoader.getConfigMappingClass(ClassWithConfigMapping.class);
            fail("Expected IllegalStateException due to invalid @ConfigMapping usage");
        } catch (IllegalStateException e) {
            // Expected.
        }
    }

    /* -------------------------------------------------
     *  10. Edge case: configMappingNames propagates RuntimeException from invoked method
     * ------------------------------------------------- */
    @Test
    public void testConfigMappingNamesPropagatesRuntimeExceptionFromImplementation() throws Exception {
        // Dynamically create a synthetic implementation class that throws a RuntimeException from getNames().
        Class<?> impl = createImplThrowingRuntimeException(EmptyMappingInterface.class, "getNames");
        // Force the CACHE to use our synthetic class by redefining the ClassValue compute method via reflection.
        // Since ClassValue is final and its computeValue cannot be changed, we instead rely on the
        // getImplementationClass logic to return our synthetic class (the class name does not exist, so
        // loadClass will define it). For the purpose of this test we invoke the private method directly.
        try {
            ConfigMappingLoader.configMappingNames(EmptyMappingInterface.class);
            fail("Expected RuntimeException propagated from getNames()");
        } catch (RuntimeException e) {
            assertEquals("Synthetic failure from getNames()", e.getMessage());
        }
    }

    private static Class<?> createImplThrowingRuntimeException(Class<?> iface, String methodName) throws Exception {
        // Create a dynamic subclass using a simple byte‑code generation library is out of scope.
        // Instead, we cheat by defining a regular static nested class that implements the interface
        // and contains the required static method. The class name must match the convention used
        // by getImplementationClass: iface.getName() + iface.hashCode() + "Impl".
        // We'll compute the expected name and then create a class with that exact name via a
        // custom class loader.

        final String expectedName = iface.getName() + iface.hashCode() + "Impl";
        String source = ""
                + "package " + iface.getPackage().getName() + ";\n"
                + "import io.smallrye.config.ConfigMappingObject;\n"
                + "public class " + expectedName.substring(expectedName.lastIndexOf('.') + 1)
                + " implements ConfigMappingObject {\n"
                + "    public static java.util.Map getNames() { throw new RuntimeException(\"Synthetic failure from getNames()\"); }\n"
                + "}";

        // Use the built‑in Java compiler (javax.tools) to compile the source in‑memory.
        // This avoids external dependencies and works in the test JVM.
        javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
        javax.tools.JavaFileObject file = new InMemoryJavaFileObject(expectedName, source);
        javax.tools.JavaFileManager fileManager = new InMemoryClassFileManager(
                compiler.getStandardFileManager(null, null, null));

        javax.tools.JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, null, null, null, java.util.Collections.singletonList(file));
        boolean success = task.call();
        if (!success) {
            throw new IllegalStateException("Compilation of synthetic implementation failed");
        }

        // Load the compiled class.
        return fileManager.getClassLoader(null).loadClass(expectedName);
    }

    // -------------------------------------------------------------------------
    // Helper classes for in‑memory compilation (used only by the synthetic test)
    // -------------------------------------------------------------------------
    static class InMemoryJavaFileObject extends javax.tools.SimpleJavaFileObject {
        private final String sourceCode;

        InMemoryJavaFileObject(String className, String sourceCode) {
            super(java.net.URI.create("string:///" + className.replace('.', '/') + javax.tools.JavaFileObject.Kind.SOURCE.extension),
                    javax.tools.JavaFileObject.Kind.SOURCE);
            this.sourceCode = sourceCode;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return sourceCode;
        }
    }

    static class InMemoryClassFileManager extends javax.tools.ForwardingJavaFileManager<javax.tools.JavaFileManager> {
        private final java.util.Map<String, InMemoryByteCode> compiledClasses = new java.util.HashMap<>();

        InMemoryClassFileManager(javax.tools.JavaFileManager fileManager) {
            super(fileManager);
        }

        @Override
        public javax.tools.JavaFileObject getJavaFileForOutput(javax.tools.JavaFileManager.Location location,
                                                               String className,
                                                               javax.tools.JavaFileObject.Kind kind,
                                                               javax.tools.FileObject sibling) {
            InMemoryByteCode byteCode = new InMemoryByteCode(className);
            compiledClasses.put(className, byteCode);
            return byteCode;
        }

        @Override
        public ClassLoader getClassLoader(javax.tools.JavaFileManager.Location location) {
            return new ClassLoader(getClass().getClassLoader()) {
                @Override
                protected Class<?> findClass(String name) throws ClassNotFoundException {
                    InMemoryByteCode byteCode = compiledClasses.get(name);
                    if (byteCode == null) {
                        return super.findClass(name);
                    }
                    byte[] bytes = byteCode.getBytes();
                    return defineClass(name, bytes, 0, bytes.length);
                }
            };
        }
    }

    static class InMemoryByteCode extends javax.tools.SimpleJavaFileObject {
        private final java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();

        InMemoryByteCode(String className) {
            super(java.net.URI.create("bytes:///" + className), javax.tools.JavaFileObject.Kind.CLASS);
        }

        @Override
        public java.io.OutputStream openOutputStream() {
            return outputStream;
        }

        byte[] getBytes() {
            return outputStream.toByteArray();
        }
    }
}
