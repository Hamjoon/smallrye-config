import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.dynamic.loading.ClassLoadingStrategy.Default;
import net.bytebuddy.implementation.SuperMethodCall;
import net.bytebuddy.description.modifier.Visibility;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getImplementationClass_Test {

    /**
     * Minimal mapping interface used for the positive test cases.
     */
//     @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    /**
     * A class that is *not* a {@code @ConfigMapping}.  It is deliberately
     * annotated with {@code @ConfigProperties} to mimic a typical misuse
     * scenario and to ensure the loader does not treat it as a mapping.
     */
//     @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        public String host;

        public int port;
    }

    /* ---------------------------------------------------------------------- */
    private static class ControllableClassLoader extends ClassLoader {

        private final Map<String, Class<?>> registry = new HashMap<>();

        private final Map<String, Throwable> failures = new HashMap<>();

        ControllableClassLoader(ClassLoader parent) {
            super(parent);
        }

        void register(String name, Class<?> clazz) {
            registry.put(name, clazz);
        }

        void failWith(String name, Throwable t) {
            failures.put(name, t);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            // First, check for an explicit failure.
            if (failures.containsKey(name)) {
                Throwable t = failures.get(name);
                if (t instanceof ClassNotFoundException) {
                    throw (ClassNotFoundException) t;
                }
                if (t instanceof RuntimeException) {
                    throw (RuntimeException) t;
                }
                if (t instanceof Error) {
                    throw (Error) t;
                }
                // Wrap checked exceptions in a ClassNotFoundException.
                throw new ClassNotFoundException("Failed to load " + name, t);
            }
            // Then, check for a pre‑registered class.
            if (registry.containsKey(name)) {
                return registry.get(name);
            }
            // Delegate to parent for everything else.
            return super.loadClass(name, resolve);
        }
    }

    @Nested
    class ImplementationClassExistsAndIsAssignable {

        /**
         * The generated implementation class exists, implements the interface,
         * and extends {@link ConfigMappingObject}.  The loader should return it
         * without consulting {@code ConfigMappingInterface}.
         */
        @Test
        void assignableImplementationIsReturned() throws Exception {
            // Arrange -------------------------------------------------------
            ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
            String ifaceName = "test.AssignableMapping";
            Class<?> iface = generateInterfaceAndImpl(ifaceName, true, true, true, loader);
            // Act -----------------------------------------------------------
            Class<? extends ConfigMappingObject> result = getImplementationClass(iface);
            // Assert --------------------------------------------------------
            assertNotNull(result);
            assertEquals(generatedImplName(iface), result.getName(), "Returned class should be the generated implementation");
            assertTrue(ConfigMappingObject.class.isAssignableFrom(result), "Implementation must extend ConfigMappingObject");
            assertTrue(iface.isAssignableFrom(result), "Implementation must implement the interface");
        }
    }

    @Nested
    class ImplementationClassExistsButNotAssignable_MappingMetadataPresent {

//         @Test
//         void fallbackToLoadClassWhenNotAssignable() throws Exception {
//             // Arrange -------------------------------------------------------
//             ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
//             String ifaceName = "test.NonAssignableMapping";
//             // Create an impl that does NOT implement the interface.
//             Class<?> iface = generateInterfaceAndImpl(ifaceName, true, false, true, loader);
//             // Mock ConfigMappingInterface.getConfigurationInterface to return metadata.
//             try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(dummyMetadata());
//                 // Mock loadClass to return a dummy class.
//                 Class<?> generated = new ByteBuddy().subclass(ConfigMappingObject.class).name("test.GeneratedMappingClass").make().load(loader, Default.INJECTION).getLoaded();
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(iface, dummyMetadata())).thenReturn(generated);
//                 // Act -------------------------------------------------------
//                 Class<? extends ConfigMappingObject> result = getImplementationClass(iface);
//                 // Assert ----------------------------------------------------
//                 assertEquals(generated, result, "When the generated impl is not assignable, the loader should fall back to loadClass");
//             }
//         }
    }

    @Nested
    class ImplementationClassExistsButNotAssignable_MappingMetadataAbsent {

        @Test
        void throwsClassIsNotAMappingException() throws Exception {
            // Arrange -------------------------------------------------------
            ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
            String ifaceName = "test.OrphanMapping";
            // Impl exists but does NOT implement the interface.
            Class<?> iface = generateInterfaceAndImpl(ifaceName, true, false, true, loader);
            // Mock ConfigMappingInterface to return null (no metadata).
            try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
                cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(null);
                // Act & Assert ------------------------------------------------
                assertThrows(ConfigMessages.ClassIsNotAMappingException.class, () -> getImplementationClass(iface), "When no metadata is available the method must throw the ConfigMessages exception");
            }
        }
    }

    @Nested
    class ImplementationClassNotFound_MappingMetadataPresent {

//         @Test
//         void loadsFromMetadataWhenImplMissing() throws Exception {
//             // Arrange -------------------------------------------------------
//             ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
//             String ifaceName = "test.MissingImplMapping";
//             // No implementation class is generated.
//             Class<?> iface = generateInterfaceAndImpl(ifaceName, false, false, false, loader);
//             // Mock ConfigMappingInterface to return metadata.
//             try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(dummyMetadata());
//                 // Mock loadClass to return a dummy generated class.
//                 Class<?> generated = new ByteBuddy().subclass(ConfigMappingObject.class).name("test.GeneratedFromMetadata").make().load(loader, Default.INJECTION).getLoaded();
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(iface, dummyMetadata())).thenReturn(generated);
//                 // Act -------------------------------------------------------
//                 Class<? extends ConfigMappingObject> result = getImplementationClass(iface);
//                 // Assert ----------------------------------------------------
//                 assertEquals(generated, result, "When the generated impl cannot be loaded, the method should return the class from loadClass");
//             }
//         }
    }

    @Nested
    class ImplementationClassNotFound_MappingMetadataAbsent {

        @Test
        void throwsClassIsNotAMappingExceptionWhenNoMetadata() throws Exception {
            // Arrange -------------------------------------------------------
            ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
            String ifaceName = "test.Unmapped";
            // No implementation class generated.
            Class<?> iface = generateInterfaceAndImpl(ifaceName, false, false, false, loader);
            // Mock ConfigMappingInterface to return null.
            try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
                cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(null);
                // Act & Assert ------------------------------------------------
                assertThrows(ConfigMessages.ClassIsNotAMappingException.class, () -> getImplementationClass(iface), "When no implementation and no metadata exist, the method must throw the ConfigMessages exception");
            }
        }
    }

    @Nested
    class ImplementationClassExists_AssignableBypassesMetadata {

//         @Test
//         void returnsImplWithoutCallingLoadClass() throws Exception {
//             // Arrange -------------------------------------------------------
//             ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
//             String ifaceName = "test.EarlyReturnMapping";
//             Class<?> iface = generateInterfaceAndImpl(ifaceName, true, true, true, loader);
//             // Mock ConfigMappingInterface and loadClass – they should NOT be invoked.
//             try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
//                 // Act -------------------------------------------------------
//                 Class<? extends ConfigMappingObject> result = getImplementationClass(iface);
//                 // Assert ----------------------------------------------------
//                 assertEquals(generatedImplName(iface), result.getName(), "The assignable implementation should be returned directly");
//                 // Verify that the static helpers were never called.
//                 cfgMock.verifyNoInteractions();
//                 loaderMock.verifyNoInteractions();
//             }
//         }
    }

    @Nested
    class NullTypeParameter {

        @Test
        void nullArgumentLeadsToNPE() {
            assertThrows(NullPointerException.class, () -> getImplementationClass(null), "Passing null must result in NullPointerException");
        }
    }

    @Nested
    class PrimitiveTypeParameter {

        @Test
        void primitiveClassLeadsToNPE() {
            // int.class has a null class loader – the method will dereference it.
            assertThrows(NullPointerException.class, () -> getImplementationClass(int.class), "Primitive type should cause NullPointerException due to null class loader");
        }
    }

    @Nested
    class ArrayTypeParameter_NoGeneratedImpl_NoMetadata {

        @Test
        void arrayClassThrowsClassIsNotAMappingException() {
            assertThrows(ConfigMessages.ClassIsNotAMappingException.class, () -> getImplementationClass(String[].class), "Array types are not config‑mapping interfaces and should trigger the mapping exception");
        }
    }

    @Nested
    class LoadClassThrowsUncheckedExceptionAfterMetadataLookup {

//         @Test
//         void uncheckedExceptionFromLoadClassPropagates() throws Exception {
//             // Arrange -------------------------------------------------------
//             ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
//             String ifaceName = "test.FaultyMapping";
//             Class<?> iface = generateInterfaceAndImpl(ifaceName, false, false, false, loader);
//             // Mock metadata presence.
//             try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(dummyMetadata());
//                 // Mock loadClass to throw IllegalStateException.
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(iface, dummyMetadata())).thenThrow(new IllegalStateException("boom"));
//                 // Act & Assert ------------------------------------------------
//                 IllegalStateException ex = assertThrows(IllegalStateException.class, () -> getImplementationClass(iface), "Unchecked exception from loadClass must propagate unchanged");
//                 assertEquals("boom", ex.getMessage());
//             }
//         }
    }

    @Nested
    class ImplementationExists_AssignableButNotExtendConfigMappingObject {

        @Test
        void returnsClassEvenIfItDoesNotExtendConfigMappingObject() throws Exception {
            // Arrange -------------------------------------------------------
            ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
            String ifaceName = "test.NonConfigMappingAssignable";
            Class<?> iface = generateInterfaceAndImpl(ifaceName, true, true, false, loader);
            // Act -------------------------------------------------------
            Class<? extends ConfigMappingObject> result = getImplementationClass(iface);
            // Assert ----------------------------------------------------
            assertEquals(generatedImplName(iface), result.getName(), "The assignable implementation should be returned even without extending ConfigMappingObject");
        }
    }

    @Nested
    class SecurityExceptionDuringGeneratedImplLoading {

        @Test
        void securityExceptionPropagates() throws Exception {
            // Arrange -------------------------------------------------------
            ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
            // Force the loader to throw SecurityException for the generated name.
            String ifaceName = "test.SecureMapping";
            Class<?> iface = generateInterfaceAndImpl(ifaceName, false, false, false, loader);
            loader.failWith(generatedImplName(iface), new SecurityException("blocked"));
            // Mock metadata to be present (so the method would normally fall back,
            // but the exception occurs before that point).
            try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
                cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(dummyMetadata());
                // Act & Assert ------------------------------------------------
                assertThrows(SecurityException.class, () -> getImplementationClass(iface), "SecurityException from class loading must propagate");
            }
        }
    }

    @Nested
    class NoClassDefFoundErrorDuringGeneratedImplLoading {

        @Test
        void noClassDefFoundErrorPropagates() throws Exception {
            // Arrange -------------------------------------------------------
            ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
            String ifaceName = "test.BrokenMapping";
            Class<?> iface = generateInterfaceAndImpl(ifaceName, false, false, false, loader);
            loader.failWith(generatedImplName(iface), new NoClassDefFoundError("missing dep"));
            // Mock metadata to be present.
            try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
                cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(dummyMetadata());
                // Act & Assert ------------------------------------------------
                assertThrows(NoClassDefFoundError.class, () -> getImplementationClass(iface), "NoClassDefFoundError must propagate unchanged");
            }
        }
    }

    @Nested
    class BootstrapClassLoaderLeadsToNPE {

        @Test
        void bootstrapClassLoaderCausesNPE() {
            // java.lang.String is loaded by the bootstrap class loader (null).
            assertThrows(NullPointerException.class, () -> getImplementationClass(String.class), "Bootstrap class loader (null) should cause NullPointerException");
        }
    }

    @Nested
    class ConfigMappingInterfaceThrowsUncheckedExceptionAfterClassNotFound {

        @Test
        void uncheckedExceptionFromMetadataLookupPropagates() throws Exception {
            // Arrange -------------------------------------------------------
            ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
            String ifaceName = "test.FaultyMetadataMapping";
            Class<?> iface = generateInterfaceAndImpl(ifaceName, false, false, false, loader);
            loader.failWith(generatedImplName(iface), new ClassNotFoundException("not found"));
            // Mock ConfigMappingInterface to throw IllegalStateException.
            try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class)) {
                cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenThrow(new IllegalStateException("metadata failure"));
                // Act & Assert ------------------------------------------------
                IllegalStateException ex = assertThrows(IllegalStateException.class, () -> getImplementationClass(iface), "Unchecked exception from metadata lookup must propagate");
                assertEquals("metadata failure", ex.getMessage());
            }
        }
    }

    @Nested
    class LoadClassThrowsErrorAfterMetadataLookup {

//         @Test
//         void errorFromLoadClassPropagates() throws Exception {
//             // Arrange -------------------------------------------------------
//             ControllableClassLoader loader = new ControllableClassLoader(ConfigMappingLoader_getImplementationClass_Test.class.getClassLoader());
//             String ifaceName = "test.ErrorThrowingMapping";
//             Class<?> iface = generateInterfaceAndImpl(ifaceName, false, false, false, loader);
//             // Mock metadata presence.
//             try (MockedStatic<ConfigMappingInterface> cfgMock = Mockito.mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = Mockito.mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(iface)).thenReturn(dummyMetadata());
//                 // loadClass throws AssertionError.
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(iface, dummyMetadata())).thenThrow(new AssertionError("assertion failed"));
//                 // Act & Assert ------------------------------------------------
//                 AssertionError err = assertThrows(AssertionError.class, () -> getImplementationClass(iface), "Error from loadClass must propagate unchanged");
//                 assertEquals("assertion failed", err.getMessage());
//             }
//         }
    }

    // Empty marker superclass used by generated implementations.
    static class ConfigMappingObject {
    }

    // Marker interface for metadata – no methods needed for the tests.
    interface ConfigMappingMetadata {
    }

    static class ConfigMessages {

        static final ConfigMessages msg = new ConfigMessages();

        ClassIsNotAMappingException classIsNotAMapping(Class<?> type) {
            return new ClassIsNotAMappingException("Class " + type.getName() + " is not a @ConfigMapping");
        }

        static class ClassIsNotAMappingException extends RuntimeException {

            ClassIsNotAMappingException(String message) {
                super(message);
            }
        }
    }

    static class ClassIsNotAMappingException extends RuntimeException {

        ClassIsNotAMappingException(String message) {
            super(message);
        }
    }

//     static class ClassIsNotAMappingException extends RuntimeException {

        ClassIsNotAMappingException(String message) {
            super(message);
        }
    }

    // Stub that mimics the real API – in production it would contain real logic.
    static class ConfigMappingInterface {

        static ConfigMappingMetadata getConfigurationInterface(Class<?> type) {
            // Real implementation is replaced by mocks in tests.
            return null;
        }
    }

    /**
     * Returns the synthetic implementation class name that {@code ConfigMappingLoader}
     * will try to load for the given {@code type}.
     */
    private static String generatedImplName(Class<?> type) {
        return (type.getName() + type.getName().hashCode()) + "Impl";
    }

    /**
     * Generates a dynamic interface and, optionally, a matching implementation
     * class using ByteBuddy.  The implementation class is given the exact name
     * that {@code ConfigMappingLoader} expects.
     *
     * @param interfaceName
     * 		fully qualified name of the interface to generate
     * @param makeImpl
     * 		whether an implementation class should be generated
     * @param implImplements
     * 		if {@code true} the impl will implement the interface
     * @param implExtendsCMO
     * 		if {@code true} the impl will extend {@link ConfigMappingObject}
     * @param loader
     * 		class loader that will host the generated types
     * @return the generated interface {@link Class}
     */
//     private static Class<?> generateInterfaceAndImpl(String interfaceName, boolean makeImpl, boolean implImplements, boolean implExtendsCMO, ControllableClassLoader loader) throws Exception {
//         // -----------------------------------------------------------------
//         // 1️⃣  Generate the interface
//         // -----------------------------------------------------------------
//         Class<?> iface = new ByteBuddy().makeInterface().name(interfaceName).defineMethod("dummy", String.class, Visibility.PUBLIC).withoutCode().make().load(loader, Default.INJECTION).getLoaded();
//         // -----------------------------------------------------------------
//         // 2️⃣  Optionally generate the implementation class with the exact
//         //     binary name that ConfigMappingLoader will look for.
//         // -----------------------------------------------------------------
//         if (makeImpl) {
//             String implName = generatedImplName(iface);
//             ByteBuddy bb = new ByteBuddy().subclass(implExtendsCMO ? ConfigMappingObject.class : Object.class).name(implName);
//             if (implImplements) {
//                 bb = bb.implement(iface);
//             }
//             // Provide a public no‑arg constructor.
//             bb = bb.defineConstructor(Visibility.PUBLIC).intercept(SuperMethodCall.INSTANCE);
//             Class<?> impl = bb.make().load(loader, Default.INJECTION).getLoaded();
//             // Register the implementation under the generated name.
//             loader.register(implName, impl);
//         }
//         return iface;
//     }

    /**
     * Returns a dummy {@link ConfigMappingMetadata} mock – the concrete
     * type is irrelevant for the tests, only its existence matters.
     */
    private static ConfigMappingMetadata dummyMetadata() {
        return Mockito.mock(ConfigMappingMetadata.class);
    }

    /**
     * Verify that a concrete implementation class is generated for a valid
     * {@code @ConfigMapping} interface and that it can be instantiated via the
     * default (no‑arg) constructor.
     */
    @Test
    void implementationClassCanBeInstantiated() throws Exception {
        Class<? extends ConfigMappingObject> implClass = getImplementationClass(Server.class);
        assertNotNull(implClass, "Implementation class must not be null");
        // The generated class must have a public no‑arg constructor.
        Constructor<? extends ConfigMappingObject> ctor = implClass.getDeclaredConstructor();
        Object instance = ctor.newInstance();
        assertTrue(instance instanceof Server, "Instance should implement the Server interface");
    }

    /**
     * The loader caches the generated class – invoking the method a second time
     * for the same interface must return the identical {@code Class} object.
     */
    @Test
    void repeatedCallsReturnSameClass() {
        Class<? extends ConfigMappingObject> first = getImplementationClass(Server.class);
        Class<? extends ConfigMappingObject> second = getImplementationClass(Server.class);
        assertSame(first, second, "Subsequent calls should return the same Class object");
    }

    /**
     * When the supplied type is not a {@code @ConfigMapping} (e.g. a plain class
     * or a class annotated with {@code @ConfigProperties}), the loader must
     * reject it with an {@code IllegalArgumentException}.
     */
    @Test
    void nonMappingTypeThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> getImplementationClass(ServerProperties.class), "A class without @ConfigMapping should cause IllegalArgumentException");
    }

    /**
     * Delegates to {@link ConfigMappingLoader#getImplementationClass(Class)}.
     * The return type is cast to the test's {@link ConfigMappingObject} marker
     * class.
     */
//     @SuppressWarnings("unchecked")
//     private static <T> Class<? extends ConfigMappingObject> getImplementationClass(Class<T> type) {
//         return (Class<? extends ConfigMappingObject>) ConfigMappingLoader.getImplementationClass(type);
//     }
}