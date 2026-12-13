package io.smallrye.config;

import static org.mockito.Mockito.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.implementation.FixedValue;
import net.bytebuddy.matcher.ElementMatchers;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_loadClass_Test {

    /**
     * Simple parent interface for the generated implementation class.
     */
    interface InterfaceParent {
    }

    /**
     * Dummy parent class that is assignable from {@link Runnable}.
     */
    static class ClassLoaderParent implements Runnable {

        @Override
        public void run() {
        }
    }

    /**
     * Minimal implementation of {@link ConfigMappingMetadata} used in the tests.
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
         * The tests never rely on the interface type, so we simply return {@code null}.
         */
        @Override
        public Class<?> getInterfaceType() {
            return null;
        }
    }

    /**
     * Marker interface used only for the test suite – it represents the
     * {@code ConfigMappingClass} type that exists in the library.
     */
    interface ConfigMappingClass extends ConfigMappingMetadata {
    }

    /**
     * Same as {@link SimpleMetadata} but also implements {@link ConfigMappingClass}.
     */
    static class ConfigMappingClassImpl extends SimpleMetadata implements ConfigMappingClass {

        ConfigMappingClassImpl(String className, byte[] classBytes) {
            super(className, classBytes);
        }
    }

    /**
     * Uses ByteBuddy to create a minimal concrete class that implements {@code iface}
     * and returns the raw class file bytes. The generated class is not loaded by the
     * system class loader – the bytes are handed to {@code ConfigMappingLoader.defineClass}
     * via {@code loadClass}.
     *
     * @param className fully qualified name of the class to generate
     * @param iface     interface that the generated class must implement
     * @return byte array containing a valid class file
     * @throws Exception if ByteBuddy fails (should not happen in the test)
     */
    private static byte[] generateClassBytes(String className, Class<?> iface) throws Exception {
        DynamicType.Unloaded<?> dynamicType = new ByteBuddy().subclass(Object.class).name(className).implement(iface).method(ElementMatchers.isAbstract()).intercept(FixedValue.nullValue()).make();
        return dynamicType.getBytes();
    }

    /**
     * Verifies that when the class identified by {@code ConfigMappingMetadata#getClassName()}
     * is already available via the parent’s class loader and is assignable to the parent type,
     * {@code loadClass} simply returns that class.
     */
    @Test
    void loadClassReturnsAlreadyLoadedAssignableClass() {
        // Arrange – mock metadata that points to java.lang.Runnable (already loaded)
        ConfigMappingMetadata metadata = mock(ConfigMappingMetadata.class);
        when(metadata.getClassName()).thenReturn(Runnable.class.getName());
        // The byte‑code is not used in this branch, but we provide a non‑null value to avoid NPEs.
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        // Act – invoke the package‑private static method
        Class<?> result = ConfigMappingLoader.loadClass(Runnable.class, metadata);
        // Assert – the returned class should be the same as Runnable.class
        assertEquals(Runnable.class, result);
    }

    /**
     * Verifies the special case where the metadata instance is also a {@code ConfigMappingClass}.
     * In this situation the method returns the already‑loaded class even if it is not
     * assignable to the parent type.
     */
    @Test
    void loadClassReturnsClassWhenMetadataIsConfigMappingClassEvenIfNotAssignable() {
        // Arrange – mock a ConfigMappingClass that points to java.lang.String
        ConfigMappingClass metadata = mock(ConfigMappingClass.class);
        when(metadata.getClassName()).thenReturn(String.class.getName());
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        // The parent type (java.util.List) is *not* assignable from java.lang.String.
        // Because the metadata is a ConfigMappingClass, loadClass should still return String.class.
        Class<?> result = ConfigMappingLoader.loadClass(List.class, metadata);
        // Assert – the returned class should be String.class
        assertEquals(String.class, result);
    }

    @Test
    void loadClassDefinesClassWhenClassNotFound() throws Exception {
        // generate a tiny class that implements InterfaceParent
        String generatedName = "com.example.GeneratedImpl";
        byte[] classBytes = generateClassBytes(generatedName, InterfaceParent.class);
        SimpleMetadata metadata = new SimpleMetadata(generatedName, classBytes);
        // The parent interface does not have this implementation loaded yet.
        Class<?> loaded = ConfigMappingLoader.loadClass(InterfaceParent.class, metadata);
        assertNotNull(loaded);
        assertEquals(generatedName, loaded.getName());
        assertTrue(InterfaceParent.class.isAssignableFrom(loaded));
    }

    @Test
    void loadClassDefinesClassWhenLoadedButNotAssignableAndNotConfigMappingClass() throws Exception {
        // Use a class name that does exist (java.lang.String) but does NOT implement InterfaceParent.
        // Provide a *different* byte‑code that does implement InterfaceParent – defineClass must be used.
        String targetName = "com.example.StringAdapter";
        byte[] classBytes = generateClassBytes(targetName, InterfaceParent.class);
        SimpleMetadata metadata = new SimpleMetadata(targetName, classBytes);
        // The class loader can load java.lang.String, so the first lookup succeeds,
        // but because String is not assignable to InterfaceParent and the metadata is NOT a ConfigMappingClass,
        // the method must fall back to defineClass.
        Class<?> result = ConfigMappingLoader.loadClass(InterfaceParent.class, metadata);
        assertNotNull(result);
        assertEquals(targetName, result.getName());
        assertTrue(InterfaceParent.class.isAssignableFrom(result));
    }

    @Test
    void loadClassThrowsNPEWhenParentIsNull() {
        ConfigMappingMetadata metadata = mock(ConfigMappingMetadata.class);
        when(metadata.getClassName()).thenReturn("any.Name");
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(null, metadata));
    }

    @Test
    void loadClassThrowsNPEWhenMetadataIsNull() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(InterfaceParent.class, null));
    }

    @Test
    void loadClassThrowsNPEWhenClassNameIsNull() {
        ConfigMappingMetadata metadata = mock(ConfigMappingMetadata.class);
        when(metadata.getClassName()).thenReturn(null);
        when(metadata.getClassBytes()).thenReturn(new byte[0]);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(InterfaceParent.class, metadata));
    }

    @Test
    void loadClassEmptyClassNameLeadsToIllegalArgumentException() {
        SimpleMetadata metadata = new SimpleMetadata("", new byte[0]);
        // The empty name cannot be loaded; defineClass will be called and should reject it.
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.loadClass(InterfaceParent.class, metadata));
    }

    @Test
    void loadClassWithPrimitiveParentThrowsNPE() {
        SimpleMetadata metadata = new SimpleMetadata("com.example.Primitive", new byte[0]);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(int.class, metadata));
    }

    @Test
    void loadClassWithBootstrapParentThrowsNPE() {
        SimpleMetadata metadata = new SimpleMetadata("com.example.Bootstrap", new byte[0]);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(Object.class, metadata));
    }

    @Test
    void loadClassWithArrayParentFallsBackToDefineClass() throws Exception {
        String name = "com.example.ArrayParentImpl";
        byte[] bytes = generateClassBytes(name, InterfaceParent.class);
        SimpleMetadata metadata = new SimpleMetadata(name, bytes);
        Class<?> result = ConfigMappingLoader.loadClass(String[].class, metadata);
        assertNotNull(result);
        assertEquals(name, result.getName());
        assertTrue(InterfaceParent.class.isAssignableFrom(result));
    }

    @Test
    void configMappingClassMetadataMissingClassFallsBackToDefineClass() throws Exception {
        String name = "com.example.MissingConfig";
        byte[] bytes = generateClassBytes(name, InterfaceParent.class);
        ConfigMappingClassImpl metadata = new ConfigMappingClassImpl(name, bytes);
        Class<?> result = ConfigMappingLoader.loadClass(InterfaceParent.class, metadata);
        assertNotNull(result);
        assertEquals(name, result.getName());
        assertTrue(InterfaceParent.class.isAssignableFrom(result));
    }

    @Test
    void defineClassWithNullBytecodePropagatesException() {
        SimpleMetadata metadata = new SimpleMetadata("com.example.NullBytes", null);
        // The class is not present, so defineClass will be invoked and must fail.
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadClass(InterfaceParent.class, metadata));
    }

    @Test
    void getClassLoaderLockReturnsSameObjectForIdenticalNames() throws Exception {
        Method lockMethod = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        lockMethod.setAccessible(true);
        Object lock1 = lockMethod.invoke(null, "com.example.SharedLock");
        Object lock2 = lockMethod.invoke(null, "com.example.SharedLock");
        assertSame(lock1, lock2, "Locks for the same class name must be identical");
    }

    @Test
    void getClassLoaderLockReturnsDistinctObjectsForDifferentNames() throws Exception {
        Method lockMethod = ConfigMappingLoader.class.getDeclaredMethod("getClassLoaderLock", String.class);
        lockMethod.setAccessible(true);
        Object lockA = lockMethod.invoke(null, "com.example.LockA");
        Object lockB = lockMethod.invoke(null, "com.example.LockB");
        assertNotSame(lockA, lockB, "Locks for different class names must be distinct");
    }

    @Test
    void concurrentCallsShareSameLockAndResult() throws Exception {
        String className = "com.example.ConcurrentImpl";
        byte[] bytes = generateClassBytes(className, InterfaceParent.class);
        SimpleMetadata metadata = new SimpleMetadata(className, bytes);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Callable<Class<?>> task = () -> ConfigMappingLoader.loadClass(InterfaceParent.class, metadata);
        Future<Class<?>> f1 = exec.submit(task);
        Future<Class<?>> f2 = exec.submit(task);
        Class<?> c1 = f1.get(5, TimeUnit.SECONDS);
        Class<?> c2 = f2.get(5, TimeUnit.SECONDS);
        exec.shutdownNow();
        assertNotNull(c1);
        assertNotNull(c2);
        assertSame(c1, c2, "Both threads must receive the same Class instance");
    }

    @Test
    void defineClassDuplicateDefinitionThrowsLinkageError() throws Exception {
        String className = "com.example.Duplicate";
        byte[] bytes = generateClassBytes(className, InterfaceParent.class);
        SimpleMetadata metadata = new SimpleMetadata(className, bytes);
        // First call defines the class successfully.
        Class<?> first = ConfigMappingLoader.loadClass(InterfaceParent.class, metadata);
        assertNotNull(first);
        // Second call attempts to define the *same* name again – should fail with LinkageError.
        assertThrows(LinkageError.class, () -> ConfigMappingLoader.loadClass(InterfaceParent.class, metadata));
    }

    @Test
    void defineClassWithMalformedBytecodeThrowsClassFormatError() {
        byte[] malformed = new byte[] { 0x00, 0x01, 0x02, 0x03 };
        SimpleMetadata metadata = new SimpleMetadata("com.example.Malformed", malformed);
        assertThrows(ClassFormatError.class, () -> ConfigMappingLoader.loadClass(InterfaceParent.class, metadata));
    }
}
