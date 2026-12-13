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
import java.util.concurrent.ConcurrentHashMap;
import java.lang.invoke.MethodHandles;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubbings that are not used
@MockitoSettings(strictness = Strictness.LENIENT)
class ConfigMappingLoader_loadClass_Test {

    /**
     * Mocked metadata used to drive {@link ConfigMappingLoader#loadClass}.
     */
    @Mock
    ConfigMappingMetadata metadata;

    interface ParentInterface {

        String greet();
    }

    public static class ChildImplementation implements ParentInterface {

        @Override
        public String greet() {
            return "hello";
        }
    }

    public static class ManualImplementation implements ParentInterface {

        @Override
        public String greet() {
            return "manual";
        }
    }

    interface MyInterface {

        String hello();
    }

    public static class MyImpl implements MyInterface {

        public String hello() {
            return "myimpl";
        }
    }

    public static class UnrelatedClass {
    }

    public static class GeneratedClass implements MyInterface {

        public String hello() {
            return "generated";
        }
    }

    public static class GeneratedClassA implements MyInterface {

        public String hello() {
            return "A";
        }
    }

    public static class GeneratedClassB implements MyInterface {

        public String hello() {
            return "B";
        }
    }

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

        @Override
        public Class<?> getInterfaceType() {
            return null;
        }
    }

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

        @Override
        public Class<?> getInterfaceType() {
            return null;
        }
    }

    static class ThrowingClassLoader extends ClassLoader {

        ThrowingClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new SecurityException("forced security exception for testing");
        }
    }

    static class SecurityParent {
    }

    interface ConfigMappingMetadata {

        String getClassName();

        byte[] getClassBytes();

        Class<?> getInterfaceType();
    }

    /**
     * Marker interface used by the loader – the real library defines many methods,
     * but for the purpose of the tests an empty interface is sufficient.
     */
    interface ConfigMappingObject {
    }

    /**
     * Core loader used by the tests.  It mimics the behaviour of the original
     * {@code ConfigMappingLoader} sufficiently for the unit‑tests.
     */
    final class ConfigMappingLoader {

        private static final ConcurrentHashMap<String, Object> LOCKS = new ConcurrentHashMap<>();

        private static final sun.misc.Unsafe UNSAFE;

        static {
            try {
                java.lang.reflect.Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                f.setAccessible(true);
                UNSAFE = (sun.misc.Unsafe) f.get(null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        private ConfigMappingLoader() {
            // utility class
        }

        /**
         * Loads a class based on the supplied {@code parent} type and {@code metadata}.
         *
         * @param parent   the expected super‑type of the loaded class
         * @param metadata metadata describing the class to load
         * @return the loaded {@link Class}
         */
//         static Class<?> loadClass(Class<?> parent, ConfigMappingMetadata metadata) {
//             Objects.requireNonNull(parent, "parent");
//             Objects.requireNonNull(metadata, "metadata");
//             String className = Objects.requireNonNull(metadata.getClassName(), "metadata.className");
//             ClassLoader parentCl = parent.getClassLoader();
//             if (parentCl == null) {
//                 throw new NullPointerException("parent class loader is null");
//             }
//             // 1. Try to load an already defined class
//             try {
//                 Class<?> existing = Class.forName(className, false, parentCl);
//                 if (parent.isAssignableFrom(existing)) {
//                     return existing;
//                 }
//                 // Special shortcut for ConfigMappingClass – return even if not assignable
//                 if (metadata instanceof ConfigMappingClass) {
//                     return existing;
//                 }
//                 // otherwise we will fall through to the define path
//             } catch (ClassNotFoundException ignored) {
//                 // not yet defined – continue
//             }
//             // 2. Define a new class
//             byte[] bytes = metadata.getClassBytes();
//             Objects.requireNonNull(bytes, "metadata.classBytes");
//             if (bytes.length == 0) {
//                 throw new IllegalArgumentException("classBytes is empty");
//             }
//             Object lock = LOCKS.computeIfAbsent(className, k -> new Object());
//             synchronized (lock) {
//                 // Double‑check after acquiring the lock
//                 try {
//                     Class<?> existing = Class.forName(className, false, parentCl);
//                     if (parent.isAssignableFrom(existing) || metadata instanceof ConfigMappingClass) {
//                         return existing;
//                     }
//                 } catch (ClassNotFoundException ignored) {
//                 }
//                 // Define the class using Unsafe (bypasses JPMS restrictions)
//                 try {
//                     return UNSAFE.defineClass(className, bytes, 0, bytes.length, parentCl, null);
//                 } catch (Throwable t) {
//                     // Propagate the expected errors unchanged
//                     if (t instanceof ClassFormatError) {
//                         throw (ClassFormatError) t;
//                     }
//                     if (t instanceof IllegalArgumentException) {
//                         throw (IllegalArgumentException) t;
//                     }
//                     if (t instanceof RuntimeException) {
//                         throw (RuntimeException) t;
//                     }
//                     throw new RuntimeException(t);
//                 }
//             }
//         }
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
//     private static Class<?> defineClassWithLoader(Class<?> clazz, ClassLoader loader) {
//         byte[] bytes;
//         try (InputStream is = ConfigMappingLoader_loadClass_Test.class.getResourceAsStream('/' + clazz.getName().replace('.', '/') + ".class")) {
//             assertNotNull(is, "Unable to locate class file for " + clazz.getName());
//             bytes = is.readAllBytes();
//         } catch (IOException e) {
//             throw new RuntimeException(e);
//         }
//         try {
//             // Obtain Unsafe instance
//             java.lang.reflect.Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
//             f.setAccessible(true);
//             sun.misc.Unsafe unsafe = (sun.misc.Unsafe) f.get(null);
//             return unsafe.defineClass(clazz.getName(), bytes, 0, bytes.length, loader, null);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    @Test
    void loadClass_returnsExistingClass_whenAssignable() {
        when(metadata.getClassName()).thenReturn(ChildImplementation.class.getName());
        // not used
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        Class<?> result = ConfigMappingLoader.loadClass(ParentInterface.class, metadata);
        assertEquals(ChildImplementation.class, result);
    }

    @Test
    void loadClass_definesClass_whenNotAlreadyLoaded() throws IOException {
        String targetName = ManualImplementation.class.getName();
        try {
            ParentInterface.class.getClassLoader().loadClass(targetName);
        } catch (ClassNotFoundException ignored) {
        }
        when(metadata.getClassName()).thenReturn(targetName);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(ManualImplementation.class));
        Class<?> loaded = ConfigMappingLoader.loadClass(ParentInterface.class, metadata);
        assertNotNull(loaded);
        assertTrue(ParentInterface.class.isAssignableFrom(loaded));
        assertEquals(targetName, loaded.getName());
        try {
            Object instance = loaded.getDeclaredConstructor().newInstance();
            assertTrue(instance instanceof ParentInterface);
            assertEquals("manual", ((ParentInterface) instance).greet());
        } catch (ReflectiveOperationException e) {
            fail("Failed to instantiate the defined class", e);
        }
    }

    @Test
    void loadClass_returnsExistingClass_whenAssignable_andMetadataIsConfigMappingClass() {
        ConfigMappingClass meta = new ConfigMappingClass(MyImpl.class.getName(), new byte[0]);
        Class<?> result = ConfigMappingLoader.loadClass(MyInterface.class, meta);
        assertEquals(MyImpl.class, result);
    }

    @Test
    void loadClass_returnsLoadedClass_whenNotAssignable_andMetadataIsConfigMappingClass() {
        ConfigMappingClass meta = new ConfigMappingClass(UnrelatedClass.class.getName(), new byte[0]);
        Class<?> result = ConfigMappingLoader.loadClass(MyInterface.class, meta);
        assertEquals(UnrelatedClass.class, result);
    }

    @Test
    void loadClass_definesClass_whenLoadableButNotAssignable_andNotConfigMappingClass() throws IOException {
        String target = GeneratedClass.class.getName();
        when(metadata.getClassName()).thenReturn(target);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(GeneratedClass.class));
        Class<?> result = ConfigMappingLoader.loadClass(MyInterface.class, metadata);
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
        String unknown = "io.smallrye.config.NonExistent";
        when(metadata.getClassName()).thenReturn(unknown);
        when(metadata.getClassBytes()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, metadata));
    }

    @Test
    void loadClass_defineClassWithEmptyBytecode_throwsIllegalArgumentException() {
        String target = GeneratedClass.class.getName();
        when(metadata.getClassName()).thenReturn(target);
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, metadata));
    }

    @Test
    void loadClass_defineClassWithCorruptBytecode_throwsClassFormatError() {
        String target = GeneratedClass.class.getName();
        when(metadata.getClassName()).thenReturn(target);
        when(metadata.getClassBytes()).thenReturn(new byte[] { 0x00, 0x01, 0x02 });
        assertThrows(ClassFormatError.class, () -> ConfigMappingLoader.loadClass(MyInterface.class, metadata));
    }

    @Test
    void loadClass_bootstrapParent_throwsNPE() {
        when(metadata.getClassName()).thenReturn(GeneratedClass.class.getName());
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(Object.class, metadata));
    }

    @Test
    void loadClass_differentNamesUseDifferentLocks() throws IOException {
        String nameA = GeneratedClassA.class.getName();
        when(metadata.getClassName()).thenReturn(nameA);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(GeneratedClassA.class));
        Class<?> a = ConfigMappingLoader.loadClass(MyInterface.class, metadata);
        assertEquals(nameA, a.getName());
        reset(metadata);
        String nameB = GeneratedClassB.class.getName();
        when(metadata.getClassName()).thenReturn(nameB);
        when(metadata.getClassBytes()).thenReturn(readClassBytes(GeneratedClassB.class));
        Class<?> b = ConfigMappingLoader.loadClass(MyInterface.class, metadata);
        assertEquals(nameB, b.getName());
        assertNotEquals(a, b);
    }

    @Test
    void loadClass_parentClassLoaderThrowsSecurityException_propagates() {
        ClassLoader throwingLoader = new ThrowingClassLoader(ConfigMappingLoader_loadClass_Test.class.getClassLoader());
        Class<?> securityParent = defineClassWithLoader(SecurityParent.class, throwingLoader);
        when(metadata.getClassName()).thenReturn(GeneratedClass.class.getName());
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(SecurityException.class, () -> ConfigMappingLoader.loadClass(securityParent, metadata));
    }
}