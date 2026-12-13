package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingLoaderTest {

    /* -------------------------------------------------
     *  Helper types used by the tests
     * ------------------------------------------------- */

    /** A plain class annotated with @ConfigMapping – this must trigger a validation error. */
    @ConfigMapping(prefix = "plain")
    public static class ClassWithConfigMapping {}

    /** An interface annotated with @ConfigProperties – this must trigger a validation error. */
    @ConfigProperties(prefix = "props")
    public interface InterfaceWithConfigProperties {}

    /** A simple interface that is *not* a configuration mapping. */
    public interface NotAMapping {}

    /** An existing class that we will ask the loader to load. */
    public static class AlreadyLoaded {}

    /** Minimal implementation of ConfigMappingMetadata used for the loadClass tests. */
    private static class SimpleMetadata implements ConfigMappingMetadata {
        private final String className;
        private final byte[] classBytes;

        SimpleMetadata(String className, byte[] classBytes) {
            this.className = className;
            this.classBytes = classBytes;
        }

        @Override
        public Class<?> getInterfaceType() {
            return null; // not needed for the tests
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

    /** Helper to create a dummy ConfigMappingContext – the real implementation does not use the
     *  arguments for the tests we execute (the constructor of the dummy implementation class
     *  ignores the context). */
    private static ConfigMappingContext dummyContext() {
        // SmallRyeConfig is an interface from the library; using null is acceptable because the
        // dummy implementation class does not touch the config.
        return new ConfigMappingContext(null, Collections.emptyMap(), Collections.emptyMap());
    }

    /* -------------------------------------------------
     *  Tests for validateAnnotations
     * ------------------------------------------------- */

    @Test
    public void testValidateAnnotationsRejectsClassAnnotatedWithConfigMapping() {
        try {
            ConfigMappingLoader.validateAnnotations(ClassWithConfigMapping.class);
            fail("Expected IllegalStateException because @ConfigMapping is not allowed on classes");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.msg.mappingAnnotationNotSupportedInClass
            assertEquals(ConfigMessages.msg.mappingAnnotationNotSupportedInClass(ClassWithConfigMapping.class), e);
        }
    }

    @Test
    public void testValidateAnnotationsRejectsInterfaceAnnotatedWithConfigProperties() {
        try {
            ConfigMappingLoader.validateAnnotations(InterfaceWithConfigProperties.class);
            fail("Expected IllegalStateException because @ConfigProperties is not allowed on interfaces");
        } catch (IllegalStateException e) {
            // The message comes from ConfigMessages.msg.propertiesAnnotationNotSupportedInInterface
            assertEquals(ConfigMessages.msg.propertiesAnnotationNotSupportedInInterface(InterfaceWithConfigProperties.class), e);
        }
    }

    @Test
    public void testValidateAnnotationsAcceptsPlainInterface() {
        // No exception must be thrown for a normal interface without the disallowed annotations.
        ConfigMappingLoader.validateAnnotations(NotAMapping.class);
    }

    /* -------------------------------------------------
     *  Tests for getImplementationClass (negative path)
     * ------------------------------------------------- */

    @Test
    public void testGetImplementationClassThrowsForNonMappingType() {
        try {
            ConfigMappingLoader.getImplementationClass(String.class);
            fail("Expected IllegalArgumentException because String is not a mapping type");
        } catch (IllegalArgumentException e) {
            // The exception is created by ConfigMessages.msg.classIsNotAMapping
            assertEquals(ConfigMessages.msg.classIsNotAMapping(String.class), e);
        }
    }

    /* -------------------------------------------------
     *  Tests for configMappingObject (error scenario)
     * ------------------------------------------------- */

    @Test
    public void testConfigMappingObjectThrowsWhenNoImplementationFound() {
        // NotAMapping has no generated implementation class – the loader should end up throwing
        // the same IllegalArgumentException that getImplementationClass throws.
        try {
            ConfigMappingLoader.configMappingObject(NotAMapping.class, dummyContext());
            fail("Expected IllegalArgumentException because implementation class cannot be found");
        } catch (IllegalArgumentException e) {
            assertEquals(ConfigMessages.msg.classIsNotAMapping(NotAMapping.class), e);
        }
    }

    /* -------------------------------------------------
     *  Tests for getConfigMappingClass (simple pass‑through)
     * ------------------------------------------------- */

    @Test
    public void testGetConfigMappingClassReturnsOriginalWhenNoConfigMappingClass() {
        // There is no ConfigMappingClass metadata for a plain interface, therefore the method
        // should simply return the supplied type.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(NotAMapping.class);
        assertSame(NotAMapping.class, result);
    }

    /* -------------------------------------------------
     *  Tests for getConfigMapping (null result)
     * ------------------------------------------------- */

    @Test
    public void testGetConfigMappingReturnsNullWhenNoInterfaceMetadata() {
        // Because NotAMapping is not a mapping interface, the static helper returns null.
        ConfigMappingInterface result = ConfigMappingLoader.getConfigMapping(NotAMapping.class);
        assertNull(result);
    }

    /* -------------------------------------------------
     *  Tests for getConfigMappingsMetadata (empty list)
     * ------------------------------------------------- */

    @Test
    public void testGetConfigMappingsMetadataReturnsEmptyForNonMappingType() {
        List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(NotAMapping.class);
        assertTrue("Expected an empty list for a non‑mapping type", metadata.isEmpty());
    }

    /* -------------------------------------------------
     *  Tests for loadClass – class already present
     * ------------------------------------------------- */

    @Test
    public void testLoadClassReturnsAlreadyLoadedClass() {
        // The metadata points to a class that is already loadable by the same classloader.
        SimpleMetadata metadata = new SimpleMetadata(AlreadyLoaded.class.getName(), new byte[0]);

        Class<?> loaded = ConfigMappingLoader.loadClass(ConfigMappingLoaderTest.class, metadata);
        assertSame(AlreadyLoaded.class, loaded);
    }

    /* -------------------------------------------------
     *  Tests for loadClass – class not present triggers defineClass
     * ------------------------------------------------- */

    @Test
    public void testLoadClassDefinesNewClassWhenNotFound() throws Exception {
        // We create a tiny class byte array for a class named "io.smallrye.config.GeneratedDummy".
        // The byte array is produced by compiling a simple class at runtime using the Java
        // compiler API (available in the JDK).  This keeps the test self‑contained and avoids
        // any external byte‑code generation library.
        String generatedClassName = "io.smallrye.config.GeneratedDummy";
        byte[] classBytes = compileSimpleClass(generatedClassName);

        SimpleMetadata metadata = new SimpleMetadata(generatedClassName, classBytes);

        // The class does not exist yet, so loadClass must invoke defineClass.
        Class<?> generated = ConfigMappingLoader.loadClass(ConfigMappingLoaderTest.class, metadata);
        assertEquals(generatedClassName, generated.getName());

        // Verify that the generated class can be instantiated (it has a public no‑arg ctor).
        Object instance = generated.getDeclaredConstructor().newInstance();
        assertNotNull(instance);
    }

    /* -------------------------------------------------
     *  Utility: compile a trivial class to a byte array
     * ------------------------------------------------- */

    /**
     * Compiles a minimal Java source (a public class with a public no‑arg constructor) and
     * returns the resulting bytecode.  The compilation is performed in‑memory using the
     * Java Compiler API (javax.tools).  This method is only used for the {@code loadClass}
     * test that requires a real byte array for a class that does not yet exist.
     */
    private static byte[] compileSimpleClass(String fullyQualifiedName) throws Exception {
        // Split the name into package and simple name.
        int lastDot = fullyQualifiedName.lastIndexOf('.');
        String packageName = (lastDot == -1) ? "" : fullyQualifiedName.substring(0, lastDot);
        String simpleName = fullyQualifiedName.substring(lastDot + 1);

        String source = (packageName.isEmpty() ? "" : "package " + packageName + ";\n")
                + "public class " + simpleName + " { public " + simpleName + "() {} }";

        // Use the Java Compiler API to compile the source to a byte array.
        javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("No Java compiler available – tests must run on a JDK, not a JRE");
        }

        java.io.ByteArrayOutputStream byteOut = new java.io.ByteArrayOutputStream();
        javax.tools.JavaFileObject sourceFile = new InMemoryJavaFileObject(fullyQualifiedName, source);
        javax.tools.JavaFileManager fileManager = new ForwardingJavaFileManager<javax.tools.StandardJavaFileManager>(
                compiler.getStandardFileManager(null, null, null)) {
            @Override
            public javax.tools.JavaFileObject getJavaFileForOutput(javax.tools.JavaFileManager.Location location,
                                                                   String className,
                                                                   javax.tools.JavaFileObject.Kind kind,
                                                                   javax.tools.FileObject sibling) {
                return new InMemoryJavaFileObject(className, kind) {
                    @Override
                    public java.io.OutputStream openOutputStream() {
                        return byteOut;
                    }
                };
            }
        };

        javax.tools.JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, null, null, null, java.util.Collections.singletonList(sourceFile));
        Boolean success = task.call();
        if (success == null || !success) {
            throw new IllegalStateException("Compilation failed for generated class");
        }

        return byteOut.toByteArray();
    }

    /** Simple in‑memory JavaFileObject used by the compiler. */
    private static class InMemoryJavaFileObject extends javax.tools.SimpleJavaFileObject {
        private final String source;
        private final javax.tools.JavaFileObject.Kind kind;

        InMemoryJavaFileObject(String className, String source) {
            super(java.net.URI.create("string:///" + className.replace('.', '/') + javax.tools.JavaFileObject.Kind.SOURCE.extension),
                    javax.tools.JavaFileObject.Kind.SOURCE);
            this.source = source;
            this.kind = javax.tools.JavaFileObject.Kind.SOURCE;
        }

        InMemoryJavaFileObject(String className, javax.tools.JavaFileObject.Kind kind) {
            super(java.net.URI.create("mem:///" + className.replace('.', '/') + kind.extension), kind);
            this.source = null;
            this.kind = kind;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            if (source == null) {
                throw new IllegalStateException("No source provided");
            }
            return source;
        }

        @Override
        public java.io.OutputStream openOutputStream() {
            // Not used for SOURCE kind.
            throw new UnsupportedOperationException();
        }
    }
}
