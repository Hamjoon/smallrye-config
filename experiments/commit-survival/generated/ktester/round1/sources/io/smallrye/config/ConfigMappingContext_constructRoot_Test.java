package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config.ConfigValidationException.Problem;
import static io.smallrye.config.ConfigValidationException.Problem;

// <-- added import for Problem
@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructRoot_Test {

    /**
     * Mocked configuration used only to satisfy the constructor of {@link ConfigMappingContext}.
     */
    @Mock
    SmallRyeConfig mockConfig;

    /**
     * The context under test – created as a Mockito spy so that we can stub {@code constructGroup}.
     */
    ConfigMappingContext contextSpy;

    /**
     * Plain interface – not a config‑mapping root.
     */
    interface DummyConfig {
    }

    /**
     * User‑defined config‑mapping root (normally annotated with @ConfigMapping).
     */
    interface ConfigRoot {
    }

    /**
     * Nested group that extends another config‑mapping interface.
     */
    interface NestedGroup extends ConfigRoot {
    }

    /**
     * Interface containing a default method.
     */
    interface DefaultMethodInterface {

        default String hello() {
            return "world";
        }
    }

    /**
     * Interface without @ConfigMapping annotation – should trigger validation error.
     */
    interface NoAnnotationConfig {
    }

    /**
     * Interface with an invalid method signature (has a parameter).
     */
    interface InvalidMethodConfig {

        String foo(String bar);
    }

    /**
     * Generic config‑mapping interface – not supported.
     */
    interface GenericConfigRoot<T> {

        T value();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Provide empty maps for the constructor – they are not used by the method under test.
        Map<String, java.util.List<Class<?>>> emptyRoots = Collections.emptyMap();
        Map<String, Map<String, java.util.Set<String>>> emptyNames = Collections.emptyMap();
        // Create a real instance first, then wrap it with a spy to be able to stub constructGroup.
        ConfigMappingContext realContext = new ConfigMappingContext(mockConfig, emptyRoots, emptyNames);
        contextSpy = Mockito.spy(realContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy after each test to avoid cross‑test interference.
        Mockito.reset(contextSpy);
    }

    static Stream<Arguments> delegationProvider() {
        return Stream.of(// non‑null interface types – any class works because we only test delegation
        Arguments.of(Map.class), Arguments.of(String.class), Arguments.of(DummyConfig.class), Arguments.of(ConfigRoot.class), Arguments.of(NestedGroup.class), Arguments.of(DefaultMethodInterface.class));
    }

    static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(// concrete class
        Arguments.of(Integer.class), // plain interface, not a config‑mapping root
        Arguments.of(List.class));
    }

    static Stream<Arguments> missingAnnotationProvider() {
        return Stream.of(Arguments.of(NoAnnotationConfig.class));
    }

    static Stream<Arguments> unsupportedProvider() {
        return Stream.of(// method with parameters
        Arguments.of(InvalidMethodConfig.class), // generic interface
        Arguments.of(GenericConfigRoot.class));
    }

    @Test
    void constructRootShouldDelegateToConstructGroupAndReturnItsResult() {
        // GIVEN – a stubbed result that constructGroup should return
        DummyConfig expectedInstance = mock(DummyConfig.class);
        // Stub the protected/private method constructGroup via the spy.
        // Since constructGroup is public we can stub it directly.
        doReturn(expectedInstance).when(contextSpy).constructGroup(DummyConfig.class);
        // WHEN – invoke the method under test
        DummyConfig actual = contextSpy.constructRoot(DummyConfig.class);
        // THEN – verify delegation and returned value
        verify(contextSpy, times(1)).constructGroup(DummyConfig.class);
        assertSame(expectedInstance, actual, "constructRoot must return the object produced by constructGroup");
    }

    @ParameterizedTest(name = "[{index}] interfaceType={0}")
    @MethodSource("delegationProvider")
    void constructRootShouldDelegateAndReturnResult(Class<?> interfaceType) {
        // GIVEN – a stubbed result that constructGroup should return
        Object expected = mock(interfaceType);
        doReturn(expected).when(contextSpy).constructGroup(interfaceType);
        // WHEN – invoke the method under test
        Object actual = contextSpy.constructRoot(interfaceType);
        // THEN – verify delegation and that the exact object is returned
        verify(contextSpy, times(1)).constructGroup(interfaceType);
        assertSame(expected, actual, "constructRoot must return the exact object produced by constructGroup");
    }

    @Test
    void constructRootNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> contextSpy.constructRoot(null), "constructRoot should propagate NullPointerException for a null argument");
    }

    @ParameterizedTest(name = "[{index}] invalid interfaceType={0}")
    @MethodSource("illegalArgumentProvider")
    void constructRootInvalidArgumentThrowsIllegalArgumentException(Class<?> interfaceType) {
        // GIVEN – constructGroup will throw IllegalArgumentException for the given type
        doThrow(new IllegalArgumentException("Invalid type")).when(contextSpy).constructGroup(interfaceType);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> contextSpy.constructRoot(interfaceType), "constructRoot must propagate IllegalArgumentException for invalid argument types");
        verify(contextSpy, times(1)).constructGroup(interfaceType);
    }

    @ParameterizedTest(name = "[{index}] missing annotation interfaceType={0}")
    @MethodSource("missingAnnotationProvider")
    void constructRootMissingAnnotationThrowsConfigValidationException(Class<?> interfaceType) {
        // GIVEN – constructGroup will throw ConfigValidationException
        ConfigValidationException exception = new ConfigValidationException(new Problem[0]);
        doThrow(exception).when(contextSpy).constructGroup(interfaceType);
        // WHEN / THEN
        ConfigValidationException thrown = assertThrows(ConfigValidationException.class, () -> contextSpy.constructRoot(interfaceType), "constructRoot must propagate ConfigValidationException when @ConfigMapping is missing");
        assertSame(exception, thrown, "The same exception instance should be propagated");
        verify(contextSpy, times(1)).constructGroup(interfaceType);
    }

    @ParameterizedTest(name = "[{index}] unsupported interfaceType={0}")
    @MethodSource("unsupportedProvider")
    void constructRootUnsupportedSignatureThrowsConfigValidationException(Class<?> interfaceType) {
        ConfigValidationException exception = new ConfigValidationException(new Problem[0]);
        doThrow(exception).when(contextSpy).constructGroup(interfaceType);
        ConfigValidationException thrown = assertThrows(ConfigValidationException.class, () -> contextSpy.constructRoot(interfaceType), "constructRoot must propagate ConfigValidationException for unsupported method signatures");
        assertSame(exception, thrown);
        verify(contextSpy, times(1)).constructGroup(interfaceType);
    }
}
