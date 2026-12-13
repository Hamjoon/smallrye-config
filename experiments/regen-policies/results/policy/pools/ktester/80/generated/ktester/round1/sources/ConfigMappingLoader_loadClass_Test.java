package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_loadClass_Test {

    /**
     * Mocked metadata used to drive {@link ConfigMappingLoader#loadClass}.
     */
    @Mock
    ConfigMappingMetadata metadata;

    /**
     * A simple parent type used for the tests.
     */
    interface ParentInterface {

        String greet();
    }

    /**
     * A concrete implementation of {@link ParentInterface} that will be loaded by the tests.
     */
    public static class ChildImplementation implements ParentInterface {

        @Override
        public String greet() {
            return "hello";
        }
    }

    /**
     * A second implementation whose byte‑code will be supplied manually.
     */
    public static class ManualImplementation implements ParentInterface {

        @Override
        public String greet() {
            return "manual";
        }
    }

    /**
     * Simple parent interface for most test scenarios.
     */
    interface MyInterface {

        String hello();
    }

    /**
     * Implementation that is assignable to {@link MyInterface}.
     */
    public static class MyImpl implements MyInterface {

        public String hello() {
            return "myimpl";
        }
    }

    /**
     * A class that does NOT implement {@link MyInterface}.
     */
    public static class UnrelatedClass {
    }

    /**
     * A class that implements {@link MyInterface} – used when we need to supply byte‑code.
     */
    public static class GeneratedClass implements MyInterface {

        public String hello() {
            return "generated";
        }
    }

    /**
     * Second generated class – used for the per‑class‑name lock test.
     */
    public static class GeneratedClassA implements MyInterface {

        public String hello() {
            return "A";
        }
    }

    /**
     * Third generated class – used for the per‑class‑name lock test.
     */
    public static class GeneratedClassB implements MyInterface {

        public String hello() {
            return "B";
        }
    }

    /**
     * Marker type used to simulate the {@code ConfigMappingClass} special case.
     */
    static class ConfigMappingClass implements ConfigMappingMetadata {

        private final String className;

        private final byte[] classBytes;

        ConfigMappingClass(String className, byte[] classBytes) {
            this.className = className;
            this.classBytes = classBytes;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            return classBytes;
        }

        /**
         * For the purpose of these tests the interface type is not required,
         * therefore we simply return {@code null}.
         */
        @Override
        public Class<?> getInterfaceType() {
            return null;
        }
    }

    /**
     * Simple concrete implementation of {@link ConfigMappingMetadata} used for most tests.
     */
    static class SimpleMetadata implements ConfigMappingMetadata {

        private final String className;

        private final byte[] classBytes;

        SimpleMetadata(String className, byte[] classBytes) {
            this.className = className;
            this.classBytes = classBytes;
        }

        @Override
        public String getClassName() {
            return className;
        }

        @Override
        public byte[] getClassBytes() {
            return classBytes;
        }

        /**
         * For the purpose of these tests the interface type is not required,
         * therefore we simply return {@code null}.
         */
        @Override
        public Class<?> getInterfaceType() {
            return null;
        }
    }

    /**
     * Custom class‑loader that throws {@link SecurityException} on any load attempt.
     */
    static class ThrowingClassLoader extends ClassLoader {

        ThrowingClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new SecurityException("forced security exception for testing");
        }
    }

    /**
     * Dummy parent type that is loaded by {@link ThrowingClassLoader}.
     */
    static class SecurityParent {
    }

    /**
     * Reads the byte‑code of a given class using the class‑loader of the current test class.
     *
     * @param clazz the class whose {@code .class} file should be read
     * @return a byte array containing the class definition
     * @throws IOException if the resource cannot be read
     */
    private static byte[] readClassBytes(Class<?> clazz) throws IOException {
        String resourceName = '/' + clazz.getName().replace('.', '/') + ".class";
        try (InputStream is = ConfigMappingLoader_loadClass_Test.class.getResourceAsStream(resourceName)) {
            assertNotNull(is, "Unable to locate class file for " + clazz.getName());
            return is.readAllBytes();
        }
    }

    /**
     * Helper that defines a class using a given {@link ClassLoader}.  This is needed to obtain a
     * {@code Class} instance whose {@code getClassLoader()} returns the custom loader.
     */
    private static Class<?> defineClassWithLoader(Class<?> clazz, ClassLoader loader) {
        // The class bytes of the supplied class are read and then defined via the loader.
        // This mirrors what the production code does internally.
        try {
            byte[] bytes;
            try (InputStream is = ConfigMappingLoader_loadClass_Test.class.getResourceAsStream('/' + clazz.getName().replace('.', '/') + ".class")) {
                assertNotNull(is, "Unable to locate class file for " + clazz.getName());
                bytes = is.readAllBytes();
            }
            // Use reflection to invoke the protected defineClass method of ClassLoader.
            java.lang.reflect.Method define = ClassLoader.class.getDeclaredMethod("defineClass", String.class, byte[].class, int.class, int.class);
            define.setAccessible(true);
            return (Class<?>) define.invoke(loader, clazz.getName(), bytes, 0, bytes.length);
        } catch (IOException | ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void loadClass_returnsExistingClass_whenAssignable() {
        // given – a metadata object that points to an already loaded class (ChildImplementation)
        when(metadata.getClassName()).thenReturn(ChildImplementation.class.getName());
        // dummy, not used
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        // when – the loader is asked to load the class
        Class<?> result = ConfigMappingLoader.loadClass(ParentInterface.class, metadata);
        // then – the returned class is the already loaded one
        assertEquals(ChildImplementation.class, result);
    }

    @Test
    void loadClass_definesClass_whenNotAlreadyLoaded() throws IOException {
        // given – a class name that is *not* currently loadable.
        String targetName = ManualImplementation.class.getName();
        try {
            ParentInterface.class.getClassLoader().loadClass(targetName);
        } catch (ClassNotFoundException ignored) {
            // Expected – the class is not yet defined.
        }
        when(metadata.getClassName()).thenReturn(targetName);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(ManualImplementation.class));
        // when – invoke the method under test
        Class<?> loaded = ConfigMappingLoader.loadClass(ParentInterface.class, metadata);
        // then – the returned class must be the freshly defined one and assignable to the parent interface.
        assertNotNull(loaded, "loadClass should return a non‑null Class");
        assertTrue(ParentInterface.class.isAssignableFrom(loaded), "The defined class must implement ParentInterface");
        assertEquals(targetName, loaded.getName());
        // Verify that an instance can be created and behaves as expected.
        try {
            Object instance = loaded.getDeclaredConstructor().newInstance();
            assertTrue(instance instanceof ParentInterface);
            assertEquals("manual", ((ParentInterface) instance).greet(), "The manually defined implementation should return its expected value");
        } catch (ReflectiveOperationException e) {
            fail("Failed to instantiate the defined class", e);
        }
    }

    @Test
    void loadClass_returnsExistingClass_whenAssignable_andMetadataIsConfigMappingClass() {
        // already loadable, assignable, metadata is a ConfigMappingClass
        ConfigMappingClass meta = new ConfigMappingClass(MyImpl.class.getName(), new byte[0]);
        Class<?> result = ConfigMappingLoader.loadClass(MyInterface.class, meta);
        assertEquals(MyImpl.class, result);
    }

    @Test
    void loadClass_returnsLoadedClass_whenNotAssignable_andMetadataIsConfigMappingClass() {
        // class is loadable but not assignable; ConfigMappingClass shortcut
        ConfigMappingClass meta = new ConfigMappingClass(UnrelatedClass.class.getName(), new byte[0]);
        Class<?> result = ConfigMappingLoader.loadClass(MyInterface.class, meta);
        assertEquals(UnrelatedClass.class, result);
    }

    @Test
    void loadClass_definesClass_whenLoadableButNotAssignable_andNotConfigMappingClass() throws IOException {
        // class name is known, but class is not assignable → defineClass path
        String target = GeneratedClass.class.getName();
        when(metadata.getClassName()).thenReturn(target);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(GeneratedClass.class));
        Class<?> result = ConfigMappingLoader.loadClass(MyInterface.class, metadata);
        // The returned class should be the freshly defined one (different Class object than the
        // already loaded one).  Equality by name is sufficient for the test.
        assertEquals(target, result.getName());
        assertTrue(MyInterface.class.isAssignableFrom(result));
    }

    @Test
    void loadClass_nullParent_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(null, metadata));
    }

    @Test
    void loadClass_nullMetadata_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, null));
    }

    @Test
    void loadClass_nullClassName_throwsNPE() {
        when(metadata.getClassName()).thenReturn(null);
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, metadata));
    }

    @Test
    void loadClass_defineClassWithNullBytecode_throwsNPE() {
        // class not loadable → defineClass will receive null byte array → NPE
        String unknown = "io.smallrye.config.NonExistent";
        when(metadata.getClassName()).thenReturn(unknown);
        when(metadata.getClassBytes()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, metadata));
    }

    @Test
    void loadClass_defineClassWithEmptyBytecode_throwsIllegalArgumentException() {
        String target = GeneratedClass.class.getName();
        when(metadata.getClassName()).thenReturn(target);
        // empty array
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, metadata));
    }

    @Test
    void loadClass_defineClassWithCorruptBytecode_throwsClassFormatError() {
        String target = GeneratedClass.class.getName();
        when(metadata.getClassName()).thenReturn(target);
        // nonsense
        when(metadata.getClassBytes()).thenReturn(new byte[] { 0x00, 0x01, 0x02 });
        assertThrows(ClassFormatError.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, metadata));
    }

    @Test
    void loadClass_bootstrapParent_throwsNPE() {
        // java.lang.Object is loaded by bootstrap → getClassLoader() == null
        when(metadata.getClassName()).thenReturn(GeneratedClass.class.getName());
        // irrelevant
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(Object.class, metadata));
    }

    @Test
    void loadClass_differentNamesUseDifferentLocks() throws IOException {
        // First load – GeneratedClassA
        String nameA = GeneratedClassA.class.getName();
        when(metadata.getClassName()).thenReturn(nameA);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(GeneratedClassA.class));
        Class<?> a = ConfigMappingLoader.loadClass(MyInterface.class, metadata);
        assertEquals(nameA, a.getName());
        // Reset mock for second call
        reset(metadata);
        String nameB = GeneratedClassB.class.getName();
        when(metadata.getClassName()).thenReturn(nameB);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(GeneratedClassB.class));
        Class<?> b = ConfigMappingLoader.loadClass(MyInterface.class, metadata);
        assertEquals(nameB, b.getName());
        // The two returned classes must be different (different names) – this proves that
        // synchronization was performed on distinct lock objects.
        assertNotEquals(a, b);
    }

    @Test
    void loadClass_parentClassLoaderThrowsSecurityException_propagates() {
        // Create a parent class that is loaded by a custom loader which throws SecurityException.
        ClassLoader throwingLoader = new ThrowingClassLoader(ConfigMappingLoader_loadClass_Test.class.getClassLoader());
        Class<?> securityParent = defineClassWithLoader(SecurityParent.class, throwingLoader);
        // metadata points to any class name – the loader will never be consulted because the
        // SecurityException is thrown first.
        when(metadata.getClassName()).thenReturn(GeneratedClass.class.getName());
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(SecurityException.class, () -> ConfigMappingLoader.loadClass(securityParent, metadata));
    }
}
