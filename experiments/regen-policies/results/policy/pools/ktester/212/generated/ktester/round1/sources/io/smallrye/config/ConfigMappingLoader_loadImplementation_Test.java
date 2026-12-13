import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_loadImplementation_Test {

    // ---------- Non‑assignable, no metadata ----------
    interface NonAssignableNoMetadata {
    }

    // ---------- Non‑assignable, with metadata ----------
    interface NonAssignableWithMetadata {
    }

    // ---------- Mapping where ConfigMappingInterface throws IllegalStateException ----------
    interface MetadataProviderFails {
    }

    class BadInit {
    }

    class NotAMapping {
    }

    @Nested
    @DisplayName("Implementation class already exists and is assignable")
    class AssignableImplementation {

//         @ParameterizedTest(name = "{index}: type={0}")
//         @MethodSource("io.smallrye.config.ConfigMappingLoader_loadImplementation_AdvancedTest#assignableProvider")
//         void loadImplementation_assignable_returnsImplementation(Class<?> type, Class<?> expectedImpl) {
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(type)).thenReturn(expectedImpl.getName());
//                 Class<?> result = ConfigMappingLoader.loadImplementation(type);
//                 assertSame(expectedImpl, result, "The method should return the existing implementation class without further processing");
//             }
//         }
    }

    @Nested
    @DisplayName("Implementation class exists but is NOT assignable – no metadata")
    class NonAssignableNoMetadataTests {

//         @ParameterizedTest(name = "{index}: type={0}")
//         @MethodSource("io.smallrye.config.ConfigMappingLoader_loadImplementation_AdvancedTest#nonAssignableNoMetadataProvider")
//         void loadImplementation_nonAssignable_noMetadata_throwsIllegalArgumentException(Class<?> type) {
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(type)).thenReturn(NonAssignableImpl.class.getName());
//                 // metadata absent
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(type)).thenReturn(null);
//                 assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.loadImplementation(type), "When the implementation class is not assignable and no metadata is present, an IllegalArgumentException must be thrown");
//             }
//         }
    }

    @Nested
    @DisplayName("Implementation class exists but is NOT assignable – metadata present")
    class NonAssignableWithMetadataTests {

//         @ParameterizedTest(name = "{index}: type={0}")
//         @MethodSource("io.smallrye.config.ConfigMappingLoader_loadImplementation_AdvancedTest#nonAssignableWithMetadataProvider")
//         void loadImplementation_nonAssignable_withMetadata_delegatesToLoadClass(Class<?> type, Class<?> generated) {
//             ConfigMappingMetadata dummyMetadata = mock(ConfigMappingMetadata.class);
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(type)).thenReturn(NonAssignableWithMetadataImpl.class.getName());
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(type)).thenReturn(dummyMetadata);
//                 // Mock the package‑private loadClass to return our generated class
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(type, dummyMetadata)).thenReturn(generated);
//                 Class<?> result = ConfigMappingLoader.loadImplementation(type);
//                 assertSame(generated, result, "When the existing class is not assignable but metadata exists, loadClass should be invoked and its result returned");
//             }
//         }
    }

    @Nested
    @DisplayName("ConfigMappingInterface.getConfigurationInterface throws IllegalStateException")
    class MetadataProviderFailsTests {

//         @Test
//         void loadImplementation_metadataProviderFails_throwsIllegalStateException() {
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(MetadataProviderFails.class)).thenReturn("non.existent.Name");
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(MetadataProviderFails.class)).thenThrow(new IllegalStateException("metadata provider failure"));
//                 assertThrows(IllegalStateException.class, () -> ConfigMappingLoader.loadImplementation(MetadataProviderFails.class), "If ConfigMappingInterface.getConfigurationInterface throws, the exception must propagate unchanged");
//             }
//         }
    }

    @Nested
    @DisplayName("Implementation class NOT found – no metadata")
    class MissingImplementationNoMetadata {

//         @ParameterizedTest(name = "{index}: type={0}")
//         @MethodSource("io.smallrye.config.ConfigMappingLoader_loadImplementation_AdvancedTest#missingImplNoMetadataProvider")
//         void loadImplementation_missingImpl_noMetadata_throwsIllegalArgumentException(Class<?> type) {
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(type)).thenReturn("non.existent.ClassName");
//                 // metadata absent
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(type)).thenReturn(null);
//                 assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.loadImplementation(type), "When the implementation class cannot be loaded and no metadata is present, an IllegalArgumentException must be thrown");
//             }
//         }
    }

    @Nested
    @DisplayName("Implementation class NOT found – metadata present")
    class MissingImplementationWithMetadata {

//         @ParameterizedTest(name = "{index}: type={0}")
//         @MethodSource("io.smallrye.config.ConfigMappingLoader_loadImplementation_AdvancedTest#missingImplWithMetadataProvider")
//         void loadImplementation_missingImpl_withMetadata_delegatesToLoadClass(Class<?> type, Class<?> generated) {
//             ConfigMappingMetadata dummyMetadata = mock(ConfigMappingMetadata.class);
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(type)).thenReturn("non.existent.ClassName");
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(type)).thenReturn(dummyMetadata);
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(type, dummyMetadata)).thenReturn(generated);
//                 Class<?> result = ConfigMappingLoader.loadImplementation(type);
//                 assertSame(generated, result, "When the implementation class cannot be loaded but metadata exists, loadClass should be invoked and its result returned");
//             }
//         }
    }

    @Nested
    @DisplayName("Null type argument")
    class NullArgument {

//         @Test
//         void loadImplementation_nullType_throwsNullPointerException() {
//             assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadImplementation(null), "Calling loadImplementation with a null argument must result in NullPointerException");
//         }
    }

    @Nested
    @DisplayName("Primitive type argument")
    class PrimitiveArgument {

//         @Test
//         void loadImplementation_primitiveType_throwsNullPointerException() {
//             assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadImplementation(int.class), "Calling loadImplementation with a primitive type must result in NullPointerException");
//         }
    }

    @Nested
    @DisplayName("Array type argument")
    class ArrayArgument {

//         @Test
//         void loadImplementation_arrayType_throwsNullPointerException() {
//             assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadImplementation(String[].class), "Calling loadImplementation with an array type must result in NullPointerException");
//         }
    }

    @Nested
    @DisplayName("Implementation class name is null")
    class NullImplementationName {

//         @Test
//         void loadImplementation_nullImplementationName_throwsNullPointerException() {
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(NullNameMapping.class)).thenReturn(null);
//                 assertThrows(NullPointerException.class, () -> ConfigMappingLoader.loadImplementation(NullNameMapping.class), "When ConfigMappingInterface returns null as the implementation class name, a NullPointerException must be propagated");
//             }
//         }
    }

    @Nested
    @DisplayName("loadClass throws ConfigException (simulated with RuntimeException)")
    class LoadClassThrowsConfigException {

//         @Test
//         void loadImplementation_loadClassThrowsConfigException_propagatesException() {
//             ConfigMappingMetadata dummyMetadata = mock(ConfigMappingMetadata.class);
//             RuntimeException configException = new RuntimeException("simulated ConfigException");
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(FaultyMapping.class)).thenReturn("non.existent.Name");
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(FaultyMapping.class)).thenReturn(dummyMetadata);
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(FaultyMapping.class, dummyMetadata)).thenThrow(configException);
//                 RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingLoader.loadImplementation(FaultyMapping.class), "Exceptions thrown by loadClass must be propagated unchanged");
//                 assertSame(configException, thrown, "The exact exception instance should be propagated");
//             }
//         }
    }

    @Nested
    @DisplayName("loadClass throws IllegalArgumentException")
    class LoadClassThrowsIllegalArgumentException {

//         @Test
//         void loadImplementation_loadClassThrowsIllegalArgumentException_propagatesException() {
//             ConfigMappingMetadata dummyMetadata = mock(ConfigMappingMetadata.class);
//             IllegalArgumentException iae = new IllegalArgumentException("bad argument");
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(IllegalArgMapping.class)).thenReturn("non.existent.Name");
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(IllegalArgMapping.class)).thenReturn(dummyMetadata);
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(IllegalArgMapping.class, dummyMetadata)).thenThrow(iae);
//                 IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.loadImplementation(IllegalArgMapping.class), "IllegalArgumentException from loadClass must be propagated");
//                 assertSame(iae, thrown);
//             }
//         }
    }

    @Nested
    @DisplayName("loadClass returns a non‑assignable class")
    class LoadClassReturnsNonAssignable {

//         @Test
//         void loadImplementation_loadClassReturnsNonAssignable_returnsClass() {
//             ConfigMappingMetadata dummyMetadata = mock(ConfigMappingMetadata.class);
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class);
//                 MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(NonAssignableWithMetadata2.class)).thenReturn("non.existent.Name");
//                 cfgMock.when(() -> ConfigMappingInterface.getConfigurationInterface(NonAssignableWithMetadata2.class)).thenReturn(dummyMetadata);
//                 loaderMock.when(() -> ConfigMappingLoader.loadClass(NonAssignableWithMetadata2.class, dummyMetadata)).thenReturn(GeneratedNonAssignable.class);
//                 Class<?> result = ConfigMappingLoader.loadImplementation(NonAssignableWithMetadata2.class);
//                 assertSame(GeneratedNonAssignable.class, result, "When loadClass returns a class that does not implement the interface, the loader must still return that class");
//             }
//         }
    }

    @Nested
    @DisplayName("Implementation class initialization throws ExceptionInInitializerError")
    class InitErrorMappingTest {

//         @Test
//         void loadImplementation_initError_propagatesError() {
//             // Create a class whose static initializer throws an Error.
//             class BadInit {
// 
//                 static {
//                     if (true) {
//                         throw new ExceptionInInitializerError("bad init");
//                     }
//                 }
//             }
//             try (MockedStatic<ConfigMappingInterface> cfgMock = mockStatic(ConfigMappingInterface.class)) {
//                 cfgMock.when(() -> ConfigMappingInterface.getImplementationClassName(InitErrorMapping.class)).thenReturn(BadInit.class.getName());
//                 // The class loading will trigger the static initializer error.
//                 assertThrows(ExceptionInInitializerError.class, () -> ConfigMappingLoader.loadImplementation(InitErrorMapping.class), "ExceptionInInitializerError must propagate unchanged");
//             }
//         }
    }

//     class BadInit {

        static {
            if (true) {
                throw new ExceptionInInitializerError("bad init");
            }
        }
    }

//     class BadInit {

        static {
            if (true) {
                throw new ExceptionInInitializerError("bad init");
            }
        }
    }

//     class NotAMapping {
    }

//     @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    // because the metadata is produced by {@code getConfigMappingsMetadata}.
    interface ServerManual {

        String host();

        int port();
    }

    // ---------- Assignable case ----------
    interface AssignableMapping {
    }

    static class AssignableMappingImpl implements AssignableMapping {
    }

    // ---------- Non‑assignable, no metadata ----------
//     interface NonAssignableNoMetadata {
    }

    // does NOT implement the interface
    static class NonAssignableImpl {
    }

    // ---------- Non‑assignable, with metadata ----------
//     interface NonAssignableWithMetadata {
    }

    // does NOT implement the interface
    static class NonAssignableWithMetadataImpl {
    }

    static class GeneratedImpl implements NonAssignableWithMetadata {
    }

    // ---------- Missing implementation, no metadata ----------
    interface MissingImplNoMetadata {
    }

    // ---------- Missing implementation, with metadata ----------
    interface MissingImplWithMetadata {
    }

    static class GeneratedFromMetadata implements MissingImplWithMetadata {
    }

    // ---------- Faulty mapping – loadClass throws ConfigException ----------
    interface FaultyMapping {
    }

    // ---------- Mapping where loadClass returns a non‑assignable class ----------
    interface NonAssignableWithMetadata2 {
    }

    // does NOT implement the interface
    static class GeneratedNonAssignable {
    }

    // ---------- Mapping with null implementation class name ----------
    interface NullNameMapping {
    }

    // ---------- Mapping where ConfigMappingInterface throws IllegalStateException ----------
//     interface MetadataProviderFails {
    }

    // ---------- Mapping where loadClass throws IllegalArgumentException ----------
    interface IllegalArgMapping {
    }

    // ---------- Mapping where implementation class initialization fails ----------
    interface InitErrorMapping {
    }

//     class NotAMapping {
    }

    static List<Object[]> assignableProvider() {
        return Collections.singletonList(new Object[] { AssignableMapping.class, AssignableMappingImpl.class });
    }

    static List<Object[]> nonAssignableNoMetadataProvider() {
        return Collections.singletonList(new Object[] { NonAssignableNoMetadata.class });
    }

    static List<Object[]> nonAssignableWithMetadataProvider() {
        return Collections.singletonList(new Object[] { NonAssignableWithMetadata.class, GeneratedImpl.class });
    }

    static List<Object[]> missingImplNoMetadataProvider() {
        return Collections.singletonList(new Object[] { MissingImplNoMetadata.class });
    }

    static List<Object[]> missingImplWithMetadataProvider() {
        return Collections.singletonList(new Object[] { MissingImplWithMetadata.class, GeneratedFromMetadata.class });
    }

    static List<Object[]> loadClassThrowsConfigExceptionProvider() {
        return Collections.singletonList(new Object[] { FaultyMapping.class });
    }

    static List<Object[]> loadClassReturnsNonAssignableProvider() {
        return Collections.singletonList(new Object[] { NonAssignableWithMetadata2.class, GeneratedNonAssignable.class });
    }

    /**
     * When an implementation class already exists (generated by {@code ensureLoaded}),
     * {@code loadImplementation} must simply return that class.
     */
//     @Test
//     void loadImplementation_whenImplementationAlreadyExists_returnsClass() {
//         // Force generation of the implementation class for the mapping.
//         ConfigMappingLoader.ensureLoaded(Server.class);
//         Class<?> impl = ConfigMappingLoader.loadImplementation(Server.class);
//         assertNotNull(impl, "Implementation class should not be null");
//         assertTrue(Server.class.isAssignableFrom(impl), "Returned class must be assignable to the mapping interface");
//     }

    /**
     * When no implementation class exists but the interface is a valid config‑mapping,
     * the loader should generate the implementation via {@code loadClass}.
     */
//     @Test
//     void loadImplementation_whenImplementationMissingButMappingExists_generatesAndReturnsClass() {
//         // Obtain the metadata for the manual mapping and load the implementation manually.
//         List<ConfigMappingMetadata> metadata = ConfigMappingLoader.getConfigMappingsMetadata(ServerManual.class);
//         metadata.forEach(m -> ConfigMappingLoader.loadClass(ServerManual.class, m));
//         Class<?> impl = ConfigMappingLoader.loadImplementation(ServerManual.class);
//         assertNotNull(impl, "Generated implementation class should not be null");
//         assertTrue(ServerManual.class.isAssignableFrom(impl), "Generated class must be assignable to the mapping interface");
//     }

    /**
     * Supplying a type that is not a config‑mapping must result in an
     * {@code IllegalArgumentException}.
     */
//     @Test
//     void loadImplementation_whenTypeIsNotAMapping_throwsIllegalArgumentException() {
//         class NotAMapping {
//         }
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.loadImplementation(NotAMapping.class), "Expected an IllegalArgumentException for a non‑mapping type");
//     }
}