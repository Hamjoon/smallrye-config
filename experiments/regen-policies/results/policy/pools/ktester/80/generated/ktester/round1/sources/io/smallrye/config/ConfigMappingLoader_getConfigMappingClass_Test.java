import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.lang.reflect.UndeclaredThrowableException;
import java.security.Permission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.inject.ConfigProperties;
// import java.security.ReflectPermission;
// import org.eclipse.microprofile.config.inject.ConfigMapping;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMappingClass_Test {

//     @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    // 1. No annotation at all
    static class NoAnnotationClass {
    }

    // 2. Correctly annotated class but metadata absent
    @ConfigProperties(prefix = "valid")
    static class ValidAnnotatedClass {
    }

    // 3. Class with metadata present (used in several tests)
    @ConfigProperties(prefix = "valid")
    static class ValidAnnotatedClassWithMapping {
    }

    // Dummy implementation class used when metadata is present
    static class ValidAnnotatedClassWithMappingImpl extends ValidAnnotatedClassWithMapping {
    }

    // 5. Superclass annotated, subclass not
    @ConfigProperties(prefix = "super")
    static class SuperClassAnnotated {
    }

    static class SubClassWithoutAnnotation extends SuperClassAnnotated {
    }

    // 6. Interface annotated with ConfigProperties (treated as config‑mapping)
    @ConfigProperties(prefix = "iface")
    interface ConfigMappingInterface {
    }

    static class ConfigMappingInterfaceImpl implements ConfigMappingInterface {
    }

    // 7. Empty prefix – should be rejected by validation
    @ConfigProperties(prefix = "")
    static class EmptyPrefixAnnotatedClass {
    }

    // Dummy class used by the original test (not directly involved in new cases)
    @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        String host;

        int port;
    }

    /**
     * Helper that uses reflection to call the package‑private static method
     * {@code ConfigMappingLoader.getConfigMappingClass(Class)}.
     *
     * @param type
     * 		the type to pass to the method
     * @return the Class returned by the method
     */
    private static Class<?> invokeGetConfigMappingClass(Class<?> type) {
        try {
            Method m = ConfigMappingLoader.class.getDeclaredMethod("getConfigMappingClass", Class.class);
            m.setAccessible(true);
            return (Class<?>) m.invoke(null, type);
        } catch (Exception e) {
            fail("Unable to invoke getConfigMappingClass via reflection", e);
            // unreachable
            return null;
        }
    }

    /**
     * Verify that a class annotated with {@code @ConfigMapping} results in a generated
     * implementation class that is different from the original interface, and that the
     * generated class implements the original interface.
     */
    @Test
    void shouldReturnGeneratedClassForConfigMappingInterface() {
        // Trigger generation – the public API that eventually calls the method under test.
        Class<? extends ConfigMappingObject> implClass = ConfigMappingLoader.getImplementationClass(Server.class);
        assertNotNull(implClass, "Implementation class must not be null");
        // Directly invoke the package‑private method via reflection.
        Class<?> result = invokeGetConfigMappingClass(Server.class);
        // The result must be a generated class, not the original interface.
        assertNotSame(Server.class, result, "Generated class should differ from the original interface");
        // The generated class must implement the original interface.
        assertTrue(Server.class.isAssignableFrom(result), "Generated class must implement the Server interface");
    }

    /**
     * Verify that a type without {@code @ConfigMapping} (or {@code @ConfigProperties})
     * returns the original class unchanged.
     */
    @Test
    void shouldReturnOriginalClassWhenNoMappingMetadata() {
        Class<?> result = invokeGetConfigMappingClass(Runnable.class);
        assertSame(Runnable.class, result, "Non‑mapping type should be returned unchanged");
    }

    /**
     * 1. Validation failure – missing required annotation
     */
    @Test
    void validationFailsWhenNoConfigPropertiesOrConfigMapping() {
        Executable exec = () -> invokeGetConfigMappingClass(NoAnnotationClass.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertTrue(ex.getMessage().contains("missing @ConfigProperties") || ex.getMessage().contains("missing @ConfigMapping"), "Exception message should mention missing annotation");
    }

    /**
     * 2. ConfigMappingClass not found – fallback to original type
     */
    @Test
    void fallbackToOriginalWhenMetadataAbsent() {
        try (MockedStatic<ConfigMappingClass> mocked = Mockito.mockStatic(ConfigMappingClass.class)) {
            // simulate “no metadata”
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(ValidAnnotatedClass.class)).thenReturn(null);
            Class<?> result = invokeGetConfigMappingClass(ValidAnnotatedClass.class);
            assertSame(ValidAnnotatedClass.class, result, "When metadata is null the original class must be returned");
        }
    }

    /**
     * 3. ConfigMappingClass found – load generated implementation
     */
    @Test
    void loadsGeneratedImplementationWhenMetadataPresent() {
        ConfigMappingClass dummyMetadata = Mockito.mock(ConfigMappingClass.class);
        Class<?> generatedImpl = ValidAnnotatedClassWithMappingImpl.class;
        try (MockedStatic<ConfigMappingClass> mockedMeta = Mockito.mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> mockedLoad = Mockito.mockStatic(ConfigMappingLoader.class)) {
            mockedMeta.when(() -> ConfigMappingClass.getConfigurationClass(ValidAnnotatedClassWithMapping.class)).thenReturn(dummyMetadata);
            mockedLoad.when(() -> ConfigMappingLoader.loadClass(ValidAnnotatedClassWithMapping.class, dummyMetadata)).thenReturn(generatedImpl);
            Class<?> result = invokeGetConfigMappingClass(ValidAnnotatedClassWithMapping.class);
            assertSame(generatedImpl, result, "Generated implementation class should be returned");
            mockedLoad.verify(() -> ConfigMappingLoader.loadClass(ValidAnnotatedClassWithMapping.class, dummyMetadata), Mockito.times(1));
        }
    }

    /**
     * 4. Null type argument – IllegalArgumentException
     */
    @Test
    void nullArgumentThrowsIllegalArgumentException() {
        Executable exec = () -> invokeGetConfigMappingClass(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertTrue(ex.getMessage().contains("type must not be null"));
    }

    /**
     * 5. Primitive type argument – IllegalArgumentException
     */
    @Test
    void primitiveArgumentThrowsIllegalArgumentException() {
        Executable exec = () -> invokeGetConfigMappingClass(int.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertTrue(ex.getMessage().contains("must be a class"));
    }

    /**
     * 6. Superclass annotated – validation passes and fallback
     */
    @Test
    void superclassAnnotatedValidationPassesAndFallsBack() {
        try (MockedStatic<ConfigMappingClass> mocked = Mockito.mockStatic(ConfigMappingClass.class)) {
            // no metadata for subclass
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(SubClassWithoutAnnotation.class)).thenReturn(null);
            Class<?> result = invokeGetConfigMappingClass(SubClassWithoutAnnotation.class);
            assertSame(SubClassWithoutAnnotation.class, result, "When metadata is null the subclass itself must be returned");
        }
    }

    /**
     * 7. ConfigMappingClass throws RuntimeException – exception propagates
     */
    @Test
    void runtimeExceptionFromMetadataPropagation() {
        RuntimeException cause = new RuntimeException("unexpected error");
        try (MockedStatic<ConfigMappingClass> mocked = Mockito.mockStatic(ConfigMappingClass.class)) {
            mocked.when(() -> ConfigMappingClass.getConfigurationClass(ValidAnnotatedClassWithMapping.class)).thenThrow(cause);
            Executable exec = () -> invokeGetConfigMappingClass(ValidAnnotatedClassWithMapping.class);
            RuntimeException thrown = assertThrows(RuntimeException.class, exec);
            assertSame(cause, thrown, "The original RuntimeException must propagate unchanged");
        }
    }

    /**
     * 8. loadClass throws UndeclaredThrowableException – exception propagates
     */
    @Test
    void undeclaredThrowableExceptionFromLoadClassPropagation() {
        ConfigMappingClass dummyMetadata = Mockito.mock(ConfigMappingClass.class);
        UndeclaredThrowableException ute = new UndeclaredThrowableException(new IllegalAccessException());
        try (MockedStatic<ConfigMappingClass> mockedMeta = Mockito.mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> mockedLoad = Mockito.mockStatic(ConfigMappingLoader.class)) {
            mockedMeta.when(() -> ConfigMappingClass.getConfigurationClass(ValidAnnotatedClassWithMapping.class)).thenReturn(dummyMetadata);
            mockedLoad.when(() -> ConfigMappingLoader.loadClass(ValidAnnotatedClassWithMapping.class, dummyMetadata)).thenThrow(ute);
            Executable exec = () -> invokeGetConfigMappingClass(ValidAnnotatedClassWithMapping.class);
            UndeclaredThrowableException thrown = assertThrows(UndeclaredThrowableException.class, exec);
            assertSame(ute, thrown, "UndeclaredThrowableException must propagate unchanged");
        }
    }

    /**
     * 9. Interface annotated – generated implementation returned
     */
    @Test
    void interfaceAnnotatedGeneratesImplementation() {
        ConfigMappingClass dummyMetadata = Mockito.mock(ConfigMappingClass.class);
        Class<?> generatedImpl = ConfigMappingInterfaceImpl.class;
        try (MockedStatic<ConfigMappingClass> mockedMeta = Mockito.mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> mockedLoad = Mockito.mockStatic(ConfigMappingLoader.class)) {
            mockedMeta.when(() -> ConfigMappingClass.getConfigurationClass(ConfigMappingInterface.class)).thenReturn(dummyMetadata);
            mockedLoad.when(() -> ConfigMappingLoader.loadClass(ConfigMappingInterface.class, dummyMetadata)).thenReturn(generatedImpl);
            Class<?> result = invokeGetConfigMappingClass(ConfigMappingInterface.class);
            assertSame(generatedImpl, result, "Implementation class for annotated interface must be returned");
        }
    }

    /**
     * 10. Invalid @ConfigProperties attribute – empty prefix
     */
    @Test
    void emptyPrefixIsRejected() {
        Executable exec = () -> invokeGetConfigMappingClass(EmptyPrefixAnnotatedClass.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertTrue(ex.getMessage().contains("prefix must not be empty"));
    }

    /**
     * 11. Invalid @ConfigProperties target – enum annotated
     */
    @Test
    void enumAnnotatedWithConfigPropertiesIsRejected() {
        Executable exec = () -> invokeGetConfigMappingClass(EnumAnnotatedWithConfigProperties.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertTrue(ex.getMessage().contains("must be a class or interface"));
    }

    /**
     * 12. SecurityException while reading annotations
     */
    @Test
    void securityExceptionDuringAnnotationReadingPropagates() {
        // Install a SecurityManager that denies reflective access to annotations.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything except reading annotations
                if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Access to annotations denied");
                }
            }
        });
        try {
            Executable exec = () -> invokeGetConfigMappingClass(ValidAnnotatedClass.class);
            SecurityException se = assertThrows(SecurityException.class, exec);
            assertEquals("Access to annotations denied", se.getMessage());
        } finally {
            System.setSecurityManager(original);
        }
    }

    /**
     * 13. loadClass throws IllegalArgumentException – exception propagates
     */
    @Test
    void illegalArgumentExceptionFromLoadClassPropagation() {
        ConfigMappingClass dummyMetadata = Mockito.mock(ConfigMappingClass.class);
        IllegalArgumentException iae = new IllegalArgumentException("invalid metadata");
        try (MockedStatic<ConfigMappingClass> mockedMeta = Mockito.mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> mockedLoad = Mockito.mockStatic(ConfigMappingLoader.class)) {
            mockedMeta.when(() -> ConfigMappingClass.getConfigurationClass(ValidAnnotatedClassWithMapping.class)).thenReturn(dummyMetadata);
            mockedLoad.when(() -> ConfigMappingLoader.loadClass(ValidAnnotatedClassWithMapping.class, dummyMetadata)).thenThrow(iae);
            Executable exec = () -> invokeGetConfigMappingClass(ValidAnnotatedClassWithMapping.class);
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, exec);
            assertSame(iae, thrown, "IllegalArgumentException must propagate unchanged");
        }
    }
}