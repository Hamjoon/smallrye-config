import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.JavaFileObject.Kind;
import javax.tools.JavaFileManager.Location;
import javax.tools.JavaFileManager;
import javax.tools.StandardJavaFileManager;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import javax.tools.FileObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_loadClass_Test {

    // Mockito will create a mock for us
    @Mock
//     ConfigMappingMetadata mockMetadata;

    interface SecuredParent {
    }

    interface LocalSecuredParent {
    }

    class MemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {

        private final Map<String, ByteArrayOutputStream> compiled = new ConcurrentHashMap<>();

        MemoryFileManager(StandardJavaFileManager standardManager) {
            super(standardManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String qualifiedName, Kind kind, FileObject sibling) {
            return new SimpleJavaFileObject(URI.create("mem:///" + qualifiedName.replace('.', '/') + kind.extension), kind) {

                @Override
                public OutputStream openOutputStream() {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    compiled.put(qualifiedName, baos);
                    return baos;
                }
            };
        }

        byte[] getBytes(String qualifiedName) {
            ByteArrayOutputStream baos = compiled.get(qualifiedName);
            return baos != null ? baos.toByteArray() : null;
        }
    }

//     class LocalSecuredLoader extends SecureClassLoader {

//         @Override
//         public Class<?> loadClass(String name) throws ClassNotFoundException {
//             if (name.equals("io.smallrye.config.SecuredTarget")) {
//                 throw new SecurityException("Access denied for " + name);
//             }
//             return super.loadClass(name);
//         }
    }

//     interface LocalSecuredParent {
    }

//     interface SecuredParent {
    }

//     interface LocalSecuredParent {
    }

    /**
     * Simple in‑memory file manager that stores compiled bytecode.
     */
//     class MemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {

        private final Map<String, ByteArrayOutputStream> compiled = new ConcurrentHashMap<>();

        MemoryFileManager(StandardJavaFileManager standardManager) {
            super(standardManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String qualifiedName, Kind kind, FileObject sibling) {
            return new SimpleJavaFileObject(URI.create("mem:///" + qualifiedName.replace('.', '/') + kind.extension), kind) {

                @Override
                public OutputStream openOutputStream() {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    compiled.put(qualifiedName, baos);
                    return baos;
                }
            };
        }

        byte[] getBytes(String qualifiedName) {
            ByteArrayOutputStream baos = compiled.get(qualifiedName);
            return baos != null ? baos.toByteArray() : null;
        }
    }

    /**
     * Class loader that throws a {@link SecurityException} for a specific target class.
     */
//     class LocalSecuredLoader extends SecureClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            if (name.equals("io.smallrye.config.SecuredTarget")) {
                throw new SecurityException("Access denied for " + name);
            }
            return super.loadClass(name);
        }
    }

    /**
     * Marker interface used by the library – we only need the type, not the behaviour.
     */
    public interface ConfigMappingClass {
    }

    /**
     * Minimal interface used as the “parent” for the generated implementation.
     */
    public interface TestParent {

        void doSomething();
    }

    /**
     * Concrete parent class used for some test scenarios.
     */
    public static class ConcreteParent {

        public void doSomething() {
        }
    }

    /**
     * Simple stub implementation of {@link ConfigMappingMetadata}.
     */
//     private static class SimpleMetadata implements ConfigMappingMetadata {

        private final String className;

        private final byte[] classBytes;

        SimpleMetadata(String className, byte[] classBytes) {
            this.className = className;
            this.classBytes = classBytes;
        }

//         @Override
//         public String getClassName() {
//             return className;
//         }

//         @Override
//         public byte[] getClassBytes() {
//             return classBytes;
//         }
    }

    /**
     * Variant that also implements {@link ConfigMappingClass}.
     */
    private static class SimpleMetadataWithMappingClass extends SimpleMetadata implements ConfigMappingClass {

        SimpleMetadataWithMappingClass(String className, byte[] classBytes) {
            super(className, classBytes);
        }
    }

    /**
     * Simple class‑loader that throws a {@link SecurityException} for a specific target class.
     */
//     class SecuredLoader extends SecureClassLoader {

//         @Override
//         public Class<?> loadClass(String name) throws ClassNotFoundException {
//             if (name.equals("io.smallrye.config.SecuredTarget")) {
//                 throw new SecurityException("Access denied for " + name);
//             }
//             return super.loadClass(name);
//         }
    }

//     class MemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {

        private final Map<String, ByteArrayOutputStream> compiled = new ConcurrentHashMap<>();

        MemoryFileManager(StandardJavaFileManager standardManager) {
            super(standardManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String qualifiedName, Kind kind, FileObject sibling) {
            return new SimpleJavaFileObject(URI.create("mem:///" + qualifiedName.replace('.', '/') + kind.extension), kind) {

                @Override
                public OutputStream openOutputStream() {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    compiled.put(qualifiedName, baos);
                    return baos;
                }
            };
        }

        byte[] getBytes(String qualifiedName) {
            ByteArrayOutputStream baos = compiled.get(qualifiedName);
            return baos != null ? baos.toByteArray() : null;
        }
    }

//     class LocalSecuredLoader extends SecureClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            if (name.equals("io.smallrye.config.SecuredTarget")) {
                throw new SecurityException("Access denied for " + name);
            }
            return super.loadClass(name);
        }
    }

//     interface LocalSecuredParent {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference.
        reset(mockMetadata);
    }

    /**
     * Helper that compiles a simple Java source string in‑memory and returns the generated
     * byte‑code for the top‑level class. The compiled class implements the supplied
     * {@code parentInterfaceName} so that the resulting class can be loaded by
     * {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
     */
    private static byte[] compileImplementation(String className, String parentInterfaceName) {
        String packageName = className.substring(0, className.lastIndexOf('.'));
        String simpleName = className.substring(className.lastIndexOf('.') + 1);
        String source = "package " + packageName + ";\n" + "public class " + simpleName + " implements " + parentInterfaceName + " {\n" + "    @Override public void doSomething() {}\n" + "}\n";
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("No Java compiler available – tests must run on a JDK, not a JRE");
        }
        SimpleJavaFileObject file = new SimpleJavaFileObject(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE) {

            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        // Custom file manager that stores compiled bytecode in memory
        class MemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {

            private final Map<String, ByteArrayOutputStream> compiled = new ConcurrentHashMap<>();

            MemoryFileManager(StandardJavaFileManager standardManager) {
                super(standardManager);
            }

            @Override
            public JavaFileObject getJavaFileForOutput(Location location, String qualifiedName, Kind kind, FileObject sibling) {
                return new SimpleJavaFileObject(URI.create("mem:///" + qualifiedName.replace('.', '/') + kind.extension), kind) {

                    @Override
                    public OutputStream openOutputStream() {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        compiled.put(qualifiedName, baos);
                        return baos;
                    }
                };
            }

            byte[] getBytes(String qualifiedName) {
                ByteArrayOutputStream baos = compiled.get(qualifiedName);
                return baos != null ? baos.toByteArray() : null;
            }
        }
        StandardJavaFileManager standardFileManager = compiler.getStandardFileManager(null, null, null);
        MemoryFileManager fileManager = new MemoryFileManager(standardFileManager);
        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, null, null, null, Collections.singletonList(file));
        Boolean ok = task.call();
        assertTrue(ok, "Compilation failed for generated implementation");
        byte[] bytes = fileManager.getBytes(className);
        if (bytes == null) {
            throw new IllegalStateException("Failed to retrieve compiled bytes for " + className);
        }
        return bytes;
    }

    /**
     * Reflectively invokes the private {@code defineClass} method of {@link ConfigMappingLoader}.
     * Used only in the security‑exception test to create a parent interface with a custom loader.
     */
//     private static Class<?> defineClassReflectively(Class<?> parent, String name, byte[] bytes) throws Exception {
//         Method m = ConfigMappingLoader.class.getDeclaredMethod("defineClass", Class.class, String.class, byte[].class);
//         m.setAccessible(true);
//         return (Class<?>) m.invoke(null, parent, name, bytes);
//     }

    /**
     * When the target class already exists in the same class‑loader and is assignable to the
     * parent type, {@code loadClass} must simply return that class without trying to define a new one.
     */
//     @Test
//     void loadClass_whenClassAlreadyPresentAndAssignable_returnsExistingClass() {
//         // parent = java.util.List, target = java.util.ArrayList (assignable)
//         Class<?> parent = List.class;
//         when(mockMetadata.getClassName()).thenReturn("java.util.ArrayList");
//         // class bytes are irrelevant because the class will be found; we can return null.
//         when(mockMetadata.getClassBytes()).thenReturn(null);
//         Class<?> result = ConfigMappingLoader.loadClass(parent, mockMetadata);
//         assertEquals(ArrayList.class, result);
//         // Verify that no attempt was made to read class bytes (the method should have short‑circuited).
//         verify(mockMetadata, never()).getClassBytes();
//     }

    /**
     * When the class cannot be found, {@code loadClass} must invoke {@code defineClass}
     * with the supplied byte‑code and return the newly defined class.
     */
//     @Test
//     void loadClass_whenClassNotFound_definesAndReturnsNewClass() throws Exception {
//         // Use a unique name to guarantee the class does not already exist.
//         String generatedClassName = "io.smallrye.config.GeneratedImpl";
//         byte[] classBytes = compileImplementation(generatedClassName, ConfigMappingLoader_loadClass_Test.TestParent.class.getName());
//         // Prepare the mock metadata.
//         when(mockMetadata.getClassName()).thenReturn(generatedClassName);
//         when(mockMetadata.getClassBytes()).thenReturn(classBytes);
//         // The parent interface that the generated class implements.
//         Class<?> parent = ConfigMappingLoader_loadClass_Test.TestParent.class;
//         // Invoke the method under test.
//         Class<?> loaded = ConfigMappingLoader.loadClass(parent, mockMetadata);
//         // The returned class must be the one we just defined and must implement the parent interface.
//         assertNotNull(loaded);
//         assertEquals(generatedClassName, loaded.getName());
//         assertTrue(parent.isAssignableFrom(loaded));
//         // Verify that the byte‑code was actually requested from the metadata.
//         verify(mockMetadata).getClassBytes();
//     }

//     @Test
//     void loadClass_whenClassAlreadyPresentNonAssignableButMetadataIsConfigMappingClass_returnsExistingClass() {
//         // Simulate a class that exists but does NOT implement the parent interface.
//         // We'll use java.lang.String (does not implement TestParent) as the existing class.
//         Class<?> parent = ConfigMappingLoader_loadClass_Test.TestParent.class;
//         String className = String.class.getName();
//         // Use a real metadata instance that also implements ConfigMappingClass
//         SimpleMetadataWithMappingClass metadata = new SimpleMetadataWithMappingClass(className, null);
//         Class<?> result = ConfigMappingLoader.loadClass(parent, metadata);
//         // Expect the existing String class to be returned even though it is not assignable.
//         assertEquals(String.class, result);
//     }

//     @Test
//     void loadClass_whenClassAlreadyPresentNonAssignableAndNotConfigMappingClass_definesNewClass() throws Exception {
//         // Use a generated class name that already exists (java.lang.String) but is not assignable.
//         // Because the metadata does NOT implement ConfigMappingClass, loadClass must fall back
//         // to defineClass and therefore return a *different* class (the generated one).
//         String generatedName = "io.smallrye.config.GeneratedNonAssignable";
//         byte[] bytes = compileImplementation(generatedName, ConfigMappingLoader_loadClass_Test.TestParent.class.getName());
//         SimpleMetadata metadata = new SimpleMetadata(generatedName, bytes);
//         Class<?> result = ConfigMappingLoader.loadClass(ConfigMappingLoader_loadClass_Test.TestParent.class, metadata);
//         assertNotNull(result);
//         assertEquals(generatedName, result.getName());
//         assertTrue(ConfigMappingLoader_loadClass_Test.TestParent.class.isAssignableFrom(result));
//     }

//     @Test
//     void loadClass_nullParent_throwsNullPointerException() {
//         when(mockMetadata.getClassName()).thenReturn("java.util.ArrayList");
//         assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(null, mockMetadata));
//     }

//     @Test
//     void loadClass_nullMetadata_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(TestParent.class, null));
//     }

//     @Test
//     void loadClass_concreteParentAssignable_returnsExistingClass() {
//         // ConcreteParent is a concrete class; we use its own class name which is already loaded.
//         Class<?> parent = ConfigMappingLoader_loadClass_Test.ConcreteParent.class;
//         when(mockMetadata.getClassName()).thenReturn(ConfigMappingLoader_loadClass_Test.ConcreteParent.class.getName());
//         when(mockMetadata.getClassBytes()).thenReturn(null);
//         Class<?> result = ConfigMappingLoader.loadClass(parent, mockMetadata);
//         assertEquals(ConfigMappingLoader_loadClass_Test.ConcreteParent.class, result);
//         verify(mockMetadata, never()).getClassBytes();
//     }

//     @Test
//     void loadClass_concreteParentNonAssignable_ConfigMappingClass_returnsExistingClass() {
//         // Parent is ConcreteParent, but the existing class is java.lang.String (non‑assignable)
//         // Metadata implements ConfigMappingClass, so loadClass must return the existing class.
//         SimpleMetadataWithMappingClass metadata = new SimpleMetadataWithMappingClass(String.class.getName(), null);
//         Class<?> result = ConfigMappingLoader.loadClass(ConfigMappingLoader_loadClass_Test.ConcreteParent.class, metadata);
//         assertEquals(String.class, result);
//     }

//     @Test
//     void loadClass_concreteParentNonAssignable_NotConfigMappingClass_definesNewClass() throws Exception {
//         String generatedName = "io.smallrye.config.GeneratedConcreteParent";
//         byte[] bytes = compileImplementation(generatedName, ConfigMappingLoader_loadClass_Test.TestParent.class.getName());
//         SimpleMetadata metadata = new SimpleMetadata(generatedName, bytes);
//         Class<?> result = ConfigMappingLoader.loadClass(ConfigMappingLoader_loadClass_Test.ConcreteParent.class, metadata);
//         assertNotNull(result);
//         assertEquals(generatedName, result.getName());
//         assertTrue(ConfigMappingLoader_loadClass_Test.TestParent.class.isAssignableFrom(result));
//     }

//     @Test
//     void loadClass_concurrentCalls_defineClassInvokedOnlyOnce() throws Exception {
//         // Unique class name to guarantee ClassNotFound on first attempts.
//         String className = "io.smallrye.config.ConcurrentGenerated";
//         byte[] classBytes = compileImplementation(className, ConfigMappingLoader_loadClass_Test.TestParent.class.getName());
//         SimpleMetadata metadata = new SimpleMetadata(className, classBytes);
//         // We'll invoke loadClass from two threads at the same time.
//         ExecutorService exec = Executors.newFixedThreadPool(2);
//         CountDownLatch ready = new CountDownLatch(2);
//         CountDownLatch start = new CountDownLatch(1);
//         Callable<Class<?>> task = () -> {
//             ready.countDown();
//             start.await();
//             return ConfigMappingLoader.loadClass(ConfigMappingLoader_loadClass_Test.TestParent.class, metadata);
//         };
//         Future<Class<?>> f1 = exec.submit(task);
//         Future<Class<?>> f2 = exec.submit(task);
//         // both threads prepared
//         ready.await();
//         // let them run concurrently
//         start.countDown();
//         Class<?> c1 = f1.get(5, TimeUnit.SECONDS);
//         Class<?> c2 = f2.get(5, TimeUnit.SECONDS);
//         exec.shutdownNow();
//         assertSame(c1, c2, "Both threads must receive the same Class instance");
//         assertEquals(className, c1.getName());
//     }

//     @Test
//     void loadClass_parentWithNullClassLoader_throwsNullPointerException() {
//         // java.lang.Object is loaded by the bootstrap class loader (null)
//         when(mockMetadata.getClassName()).thenReturn("java.util.ArrayList");
//         assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(Object.class, mockMetadata));
//     }

//     @Test
//     void loadClass_nullClassName_throwsNullPointerException() {
//         SimpleMetadata metadata = new SimpleMetadata(null, new byte[0]);
//         assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(TestParent.class, metadata));
//     }

//     @Test
//     void loadClass_nullClassBytes_throwsNullPointerException() {
//         // Class is not present, so loadClass will fall back to defineClass which receives null bytes.
//         String className = "io.smallrye.config.NullBytesClass";
//         SimpleMetadata metadata = new SimpleMetadata(className, null);
//         assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(TestParent.class, metadata));
//     }

//     @Test
//     void loadClass_malformedClassBytes_throwsClassFormatError() {
//         // Provide syntactically invalid byte‑code.
//         String className = "io.smallrye.config.MalformedClass";
//         // not a valid class file
//         byte[] malformed = new byte[] { 0, 1, 2, 3, 4 };
//         SimpleMetadata metadata = new SimpleMetadata(className, malformed);
//         assertThrows(ClassFormatError.class, () -> ConfigMappingLoader.loadClass(TestParent.class, metadata));
//     }

//     @Test
//     void loadClass_securityExceptionOnLoad_propagatesSecurityException() {
//         // Custom class loader that throws SecurityException for the target class name.
//         class LocalSecuredLoader extends SecureClassLoader {
// 
//             @Override
//             public Class<?> loadClass(String name) throws ClassNotFoundException {
//                 if (name.equals("io.smallrye.config.SecuredTarget")) {
//                     throw new SecurityException("Access denied for " + name);
//                 }
//                 return super.loadClass(name);
//             }
//         }
//         // Define a dummy interface that will be used as the parent.
//         interface LocalSecuredParent {
//         }
//         Class<?> parent;
//         try {
//             byte[] parentBytes = compileImplementation("io.smallrye.config.SecuredParentImpl", Object.class.getName());
//             // Define the interface manually via the custom loader.
//             LocalSecuredLoader loader = new LocalSecuredLoader();
//             parent = loader.defineClass("io.smallrye.config.SecuredParent", parentBytes);
//         } catch (Exception e) {
//             fail("Unable to create parent class for security test", e);
//             return;
//         }
//         // Metadata points to a class name that the loader will reject.
//         SimpleMetadata metadata = new SimpleMetadata("io.smallrye.config.SecuredTarget", new byte[0]);
//         // Expect the SecurityException to bubble up.
//         assertThrows(SecurityException.class, () -> ConfigMappingLoader.loadClass(parent, metadata));
//     }
}