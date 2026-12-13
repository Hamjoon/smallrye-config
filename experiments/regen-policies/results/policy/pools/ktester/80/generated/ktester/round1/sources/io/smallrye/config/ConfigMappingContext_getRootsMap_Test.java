package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import javax.tools.*;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URI;
import java.util.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getRootsMap_Test {

    @Mock
    SmallRyeConfig // mocked to avoid heavy initialization
    mockConfig;

    /**
     * Holds the roots map passed to the constructor.
     */
    private Map<Class<?>, Set<String>> emptyRoots;

    /**
     * Instance under test.
     */
    private ConfigMappingContext context;

    /**
     * Dummy configuration root interface used for {@code constructRoot} tests.
     */
    interface DummyConfigRoot {
        // No methods – the interface is only a marker for the test.
    }

    /**
     * Simple in‑memory representation of a source file.
     */
    private static final class InMemoryJavaFileObject extends SimpleJavaFileObject {

        private final String sourceCode;

        InMemoryJavaFileObject(String className, String sourceCode) {
            super(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
            this.sourceCode = sourceCode;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return sourceCode;
        }
    }

    /**
     * In‑memory representation of a compiled class file.
     */
    private static final class ByteArrayJavaClass extends SimpleJavaFileObject {

        private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        ByteArrayJavaClass(String name, Kind kind) {
            super(URI.create("bytes:///" + name.replace('.', '/') + kind.extension), kind);
        }

        @Override
        public OutputStream openOutputStream() {
            return outputStream;
        }

        byte[] getBytes() {
            return outputStream.toByteArray();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // An empty roots map ensures the constructor does not try to construct any
        // ConfigMappingObject instances (which would require a full configuration setup).
        emptyRoots = Collections.emptyMap();
        // Create the context with the mocked config and the empty roots map.
        context = new ConfigMappingContext(mockConfig, emptyRoots);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test at the moment.
        context = null;
    }

    /**
     * Compiles a minimal Java source defining a class with the given fully‑qualified name
     * and loads it with a brand‑new {@link ClassLoader}. The resulting {@link Class}
     * object is therefore distinct from any class already loaded by the system class loader,
     * even though the binary name is identical.
     *
     * @param fullyQualifiedName the binary name of the class to generate (e.g. "io.smallrye.config.DummyConfigRoot")
     * @return a {@link Class} object loaded by an isolated class loader
     * @throws IOException                  if compilation fails
     * @throws ClassNotFoundException       if the generated class cannot be loaded
     * @throws IllegalArgumentException     if the provided name is malformed
     */
//     private static Class<?> loadDuplicateClass(String fullyQualifiedName) throws IOException, ClassNotFoundException {
//         // Split package and simple name.
//         int lastDot = fullyQualifiedName.lastIndexOf('.');
//         String packageName = (lastDot > 0) ? fullyQualifiedName.substring(0, lastDot) : "";
//         String simpleName = fullyQualifiedName.substring(lastDot + 1);
//         // Very small source – an empty interface that matches the original signature.
//         String source = "" + (packageName.isEmpty() ? "" : "package " + packageName + ";\n") + "public interface " + simpleName + " {}";
//         // In‑memory JavaFileObject.
//         JavaFileObject file = new InMemoryJavaFileObject(fullyQualifiedName, source);
//         // Compile.
//         JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
//         DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
//         JavaFileManager fileManager = new ForwardingJavaFileManager<JavaFileManager>(compiler.getStandardFileManager(diagnostics, null, null)) {
// 
//             private final Map<String, ByteArrayJavaClass> compiled = new HashMap<>();
// 
//             @Override
//             public JavaFileObject getJavaFileForOutput(Location location, String className, JavaFileObject.Kind kind, FileObject sibling) {
//                 ByteArrayJavaClass javaClass = new ByteArrayJavaClass(className, kind);
//                 compiled.put(className, javaClass);
//                 return javaClass;
//             }
// 
//             @Override
//             public ClassLoader getClassLoader(Location location) {
//                 return new ClassLoader(this.getClass().getClassLoader()) {
// 
//                     @Override
//                     protected Class<?> findClass(String name) throws ClassNotFoundException {
//                         ByteArrayJavaClass javaClass = compiled.get(name);
//                         if (javaClass == null) {
//                             return super.findClass(name);
//                         }
//                         byte[] bytes = javaClass.getBytes();
//                         return defineClass(name, bytes, 0, bytes.length);
//                     }
//                 };
//             }
//         };
//         JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, null, null, Collections.singletonList(file));
//         Boolean success = task.call();
//         if (success == null || !success) {
//             StringBuilder msg = new StringBuilder("Compilation failed:");
//             for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
//                 msg.append("\n").append(d);
//             }
//             throw new IOException(msg.toString());
//         }
//         // Load the class with the isolated class loader.
//         ClassLoader loader = ((ForwardingJavaFileManager<?, ?>) fileManager).getClassLoader(null);
//         return loader.loadClass(fullyQualifiedName);
//     }

    @Test
    void getRootsMap_ShouldReturnEmptyMapWhenNoRootsProvided() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        assertNotNull(rootsMap, "The roots map should never be null");
        assertTrue(rootsMap.isEmpty(), "The roots map should be empty when no roots are supplied");
    }

    @Test
    void getRootsMap_ShouldReturnLiveReference() {
        // Obtain the internal map reference.
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        // Modify the returned map.
        rootsMap.put(String.class, new HashMap<>());
        // The same modification must be visible when we call getRootsMap() again,
        // proving that the method returns the live internal map, not a copy.
        Map<Class<?>, Map<String, ConfigMappingObject>> again = context.getRootsMap();
        assertTrue(again.containsKey(String.class), "Modifications to the map returned by getRootsMap() should affect the context's internal state");
    }

    @Test
    void getRootsMap_MultipleCallsReturnSameInstance() {
        Map<Class<?>, Map<String, ConfigMappingObject>> first = context.getRootsMap();
        Map<Class<?>, Map<String, ConfigMappingObject>> second = context.getRootsMap();
        assertSame(first, second, "Multiple invocations must return the identical map instance (reference equality)");
    }

    @Test
    void constructRoot_PopulatesRootsMap() {
        // Act – construct a root for the dummy interface.
        DummyConfigRoot root = context.constructRoot(DummyConfigRoot.class);
        assertNotNull(root, "constructRoot should return a non‑null proxy instance");
        // Assert – the internal roots map now contains an entry for DummyConfigRoot.
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        assertTrue(rootsMap.containsKey(DummyConfigRoot.class), "After constructRoot, the roots map must contain the DummyConfigRoot class as a key");
        Map<String, ConfigMappingObject> inner = rootsMap.get(DummyConfigRoot.class);
        assertNotNull(inner, "The inner map for the newly created root must be non‑null");
        // The inner map is expected to be mutable and initially empty.
        assertTrue(inner.isEmpty(), "The inner map should be empty immediately after root construction");
    }

    @Test
    void constructRoot_InnerMapIsMutableAndInitiallyEmpty() {
        // Build the root – this populates the outer map.
        context.constructRoot(DummyConfigRoot.class);
        // Retrieve the inner map.
        Map<String, ConfigMappingObject> inner = context.getRootsMap().get(DummyConfigRoot.class);
        assertNotNull(inner, "Inner map must exist after root construction");
        // Verify mutability: add a synthetic entry and check that the size changes.
        // we only need a placeholder; null is acceptable for size check.
        ConfigMappingObject dummyObject = null;
        inner.put("some.key", dummyObject);
        assertEquals(1, inner.size(), "Inner map must reflect external modifications");
    }

    @Test
    void rootsMap_IdentitySemanticsOfClassKeys() throws Exception {
        // Load a second copy of DummyConfigRoot with a different class loader.
        Class<?> proxyClass = loadDuplicateClass(DummyConfigRoot.class.getName());
        // Ensure the two Class objects are not identical (different class loader).
        assertNotSame(DummyConfigRoot.class, proxyClass, "The proxy class must be a distinct Class object from the original");
        // Construct a root using the original class.
        context.constructRoot(DummyConfigRoot.class);
        // The map must contain the original key but NOT the proxy key.
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        assertTrue(rootsMap.containsKey(DummyConfigRoot.class), "Map should contain the original DummyConfigRoot class");
        assertFalse(rootsMap.containsKey(proxyClass), "Map must not contain a different Class object with the same binary name (IdentityHashMap uses reference equality)");
    }
}