package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.UndeclaredThrowableException;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.extension.ExtendWith;
// added import
import java.lang.reflect.InvocationTargetException;
// <-- added
import static org.mockito.Answers.CALLS_REAL_METHODS;
// <-- added
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_getConfigMappingClass_Test {

    interface DummyInterface {

        String value();
    }

    interface NoMappingInterface {

        String value();
    }

    interface WithMappingInterface {

        String value();
    }

    @ConfigProperties(prefix = "invalid")
    interface InvalidAnnotationInterface {

        String value();
    }

    interface FailingLoadInterface {

        String value();
    }

    static class ConcreteClass {

        String value() {
            return "concrete";
        }
    }

    @ConfigProperties(prefix = "props")
    interface PropertiesOnlyInterface {

        String value();
    }

    interface BrokenLookupInterface {

        String value();
    }

    static final class DummyImplementation implements WithMappingInterface {

        @Override
        public String value() {
            return "dummy";
        }
    }

    /**
     * When {@code ConfigMappingClass.getConfigurationClass(type)} returns {@code null},
     * {@code getConfigMappingClass} must return the original {@code type}.
     */
    @Test
    void shouldReturnOriginalTypeWhenNoConfigMappingClassFound() {
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(DummyInterface.class)).thenReturn(null);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(DummyInterface.class)).thenAnswer(invocation -> null);
            Class<?> result = ConfigMappingLoader.getConfigMappingClass(DummyInterface.class);
            assertSame(DummyInterface.class, result, "When no ConfigMappingClass is found the original type must be returned");
            loaderMock.verify(() -> ConfigMappingLoader.validateAnnotations(DummyInterface.class), times(1));
        }
    }

    /**
     * When a {@code ConfigMappingClass} is discovered, the method must delegate to
     * {@code loadClass(parent, metadata)} and return the class ConfigMappingLoader_getConfigMappingClass_Test
     */
    @Test
    void shouldDelegateToLoadClassWhenConfigMappingClassExists() {
        // Mock a *final* ConfigMappingClass – no extra interfaces are added.
        ConfigMappingClass mockMappingClass = mock(ConfigMappingClass.class);
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(DummyInterface.class)).thenReturn(mockMappingClass);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(DummyInterface.class)).thenAnswer(invocation -> null);
            // The loader is expected to receive *any* ConfigMappingMetadata instance.
            loaderMock.when(() -> ConfigMappingLoader.loadClass(eq(DummyInterface.class), any(ConfigMappingMetadata.class))).thenReturn(DummyImplementation.class);
            Class<?> result = ConfigMappingLoader.getConfigMappingClass(DummyInterface.class);
            assertSame(DummyImplementation.class, result, "When a ConfigMappingClass is present, the class returned by loadClass must be propagated");
            loaderMock.verify(() -> ConfigMappingLoader.validateAnnotations(DummyInterface.class), times(1));
            loaderMock.verify(() -> ConfigMappingLoader.loadClass(eq(DummyInterface.class), any(ConfigMappingMetadata.class)), times(1));
        }
    }

    /**
     * Normal behaviour – no {@code ConfigMappingClass} defined.
     * The method should simply return the original type.
     */
    @Test
    void normal_NoConfigMappingClassDefined() {
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(NoMappingInterface.class)).thenReturn(null);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(NoMappingInterface.class)).thenAnswer(invocation -> null);
            Class<?> result = ConfigMappingLoader.getConfigMappingClass(NoMappingInterface.class);
            assertSame(NoMappingInterface.class, result, "When no ConfigMappingClass is found the original type must be returned");
        }
    }

    /**
     * Normal behaviour – a {@code ConfigMappingClass} is present.
     * The method must delegate to {@code loadClass} and return its result.
     */
    @Test
    void normal_ConfigMappingClassPresent() {
        // Mock final class without extra interfaces.
        ConfigMappingClass mockMappingClass = mock(ConfigMappingClass.class);
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(WithMappingInterface.class)).thenReturn(mockMappingClass);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(WithMappingInterface.class)).thenAnswer(invocation -> null);
            loaderMock.when(() -> ConfigMappingLoader.loadClass(eq(WithMappingInterface.class), any(ConfigMappingMetadata.class))).thenReturn(DummyImplementation.class);
            Class<?> result = ConfigMappingLoader.getConfigMappingClass(WithMappingInterface.class);
            assertSame(DummyImplementation.class, result, "When a ConfigMappingClass is present, the class returned by loadClass must be propagated");
        }
    }

    /**
     * Exception handling – invalid annotations.
     * {@code validateAnnotations} throws {@link IllegalArgumentException} which must propagate.
     */
    @Test
    void exception_InvalidAnnotations() {
        try (MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(InvalidAnnotationInterface.class)).thenThrow(new IllegalArgumentException("Invalid @ConfigProperties usage"));
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingClass(InvalidAnnotationInterface.class), "Invalid annotations should cause IllegalArgumentException to propagate");
            assertEquals("Invalid @ConfigProperties usage", thrown.getMessage());
        }
    }

    /**
     * Exception handling – {@code loadClass} failure.
     * The loader should let the {@link UndeclaredThrowableException} bubble up.
     */
    @Test
    void exception_LoadClassFailure() {
        ConfigMappingClass mockMappingClass = mock(ConfigMappingClass.class);
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(FailingLoadInterface.class)).thenReturn(mockMappingClass);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(FailingLoadInterface.class)).thenAnswer(invocation -> null);
            UndeclaredThrowableException ute = new UndeclaredThrowableException(new InvocationTargetException(new RuntimeException("load failure")));
            loaderMock.when(() -> ConfigMappingLoader.loadClass(eq(FailingLoadInterface.class), any(ConfigMappingMetadata.class))).thenThrow(ute);
            UndeclaredThrowableException thrown = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.getConfigMappingClass(FailingLoadInterface.class), "loadClass failure must propagate as UndeclaredThrowableException");
            assertSame(ute, thrown);
        }
    }

    /**
     * Null input handling – a {@code NullPointerException} must be thrown.
     */
    @Test
    void exception_NullInput() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> ConfigMappingLoader.getConfigMappingClass(null), "Passing null should result in NullPointerException");
        // Message is not defined by the implementation, so we only assert the type.
    }

    /**
     * Primitive type input – validation should reject and throw {@link IllegalArgumentException}.
     */
    @Test
    void exception_PrimitiveTypeInput() {
        try (MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(int.class)).thenThrow(new IllegalArgumentException("Primitive types not allowed"));
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingClass(int.class), "Primitive type should cause IllegalArgumentException");
            assertEquals("Primitive types not allowed", thrown.getMessage());
        }
    }

    /**
     * Array type input – validation should reject and throw {@link IllegalArgumentException}.
     */
    @Test
    void exception_ArrayTypeInput() {
        try (MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(String[].class)).thenThrow(new IllegalArgumentException("Array types not allowed"));
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingClass(String[].class), "Array type should cause IllegalArgumentException");
            assertEquals("Array types not allowed", thrown.getMessage());
        }
    }

    /**
     * Non‑interface class without mapping – the original class should be returned.
     */
    @Test
    void normal_NonInterfaceWithoutMapping() {
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(ConcreteClass.class)).thenReturn(null);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(ConcreteClass.class)).thenAnswer(invocation -> null);
            Class<?> result = ConfigMappingLoader.getConfigMappingClass(ConcreteClass.class);
            assertSame(ConcreteClass.class, result, "When no mapping exists for a concrete class, the original class must be returned");
        }
    }

    /**
     * Interface annotated with {@code @ConfigProperties} but no generated mapping.
     * Validation passes, lookup returns {@code null}, so the original type is returned.
     */
    @Test
    void normal_AnnotatedInterfaceWithoutGeneratedMapping() {
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(PropertiesOnlyInterface.class)).thenReturn(null);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(PropertiesOnlyInterface.class)).thenAnswer(invocation -> null);
            Class<?> result = ConfigMappingLoader.getConfigMappingClass(PropertiesOnlyInterface.class);
            assertSame(PropertiesOnlyInterface.class, result, "Annotated interface without a generated mapping should be returned unchanged");
        }
    }

    /**
     * Unexpected exception from {@code ConfigMappingClass#getConfigurationClass}.
     * The exception must propagate unchanged.
     */
    @Test
    void exception_UncheckedLookupException() {
        try (MockedStatic<ConfigMappingClass> cfgClassMock = mockStatic(ConfigMappingClass.class);
            MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
            RuntimeException lookupException = new RuntimeException("Lookup failure");
            cfgClassMock.when(() -> ConfigMappingClass.getConfigurationClass(BrokenLookupInterface.class)).thenThrow(lookupException);
            loaderMock.when(() -> ConfigMappingLoader.validateAnnotations(BrokenLookupInterface.class)).thenAnswer(invocation -> null);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingLoader.getConfigMappingClass(BrokenLookupInterface.class), "Unchecked exception from lookup must propagate");
            assertSame(lookupException, thrown);
        }
    }
}
