package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructRoot_Test {

    /**
     * Mocked configuration used only to satisfy the {@link ConfigMappingContext} constructor.
     */
    @Mock
    SmallRyeConfig mockConfig;

    /**
     * The context under test – created as a real instance and then spied.
     */
    ConfigMappingContext contextSpy;

    interface DummyConfig {
    }

//     interface DummyConfig {
    }

//     interface DummyConfig {
    }

//     interface DummyConfig {
    }

    interface LocalDummyConfig {
    }

    /**
     * A generic dummy configuration interface used in a few tests.
     */
//     interface DummyConfig {
    }

    /**
     * A correctly annotated configuration‑mapping interface (annotation omitted for brevity).
     */
    interface ValidConfigMappingInterface {
    }

    /**
     * A class that is *not* an interface – used to trigger IllegalArgumentException.
     */
    static class NonInterfaceClass {
    }

    /**
     * Parent interface for inheritance test.
     */
    interface ParentConfigMappingInterface {
    }

    /**
     * Child interface that extends a parent mapping interface.
     */
    interface ChildConfigMappingInterface extends ParentConfigMappingInterface {
    }

    /**
     * Interface without the required {@code @ConfigMapping} annotation.
     */
    interface UnannotatedConfigInterface {
    }

    /**
     * Interface with an empty {@code prefix} attribute (invalid).
     */
    interface InvalidPrefixConfigInterface {
    }

    /**
     * Interface declaring a method with a return type that has no registered converter.
     */
    interface UnsupportedReturnTypeConfigInterface {

        java.time.LocalDateTime getTimestamp();
    }

    /**
     * Interface that creates a cycle by referencing itself (directly or indirectly).
     */
    interface CyclicConfigInterface {

        CyclicConfigInterface self();
    }

    /**
     * Interface containing a method that incorrectly declares parameters.
     */
    interface MethodWithParametersConfigInterface {

        String getValue(String arg);
    }

    /**
     * Interface where two methods map to the same configuration key.
     */
    interface DuplicatePropertyConfigInterface {

        // @ConfigProperty(name = "app.name")
        String name();

        // @ConfigProperty(name = "app.name")
        String duplicateName();
    }

    /**
     * Interface with a default value that cannot be converted to the return type.
     */
    interface InvalidDefaultValueConfigInterface {

        // @WithDefault("not-a-number")
        int number();
    }

    /**
     * Interface that returns a nested group lacking {@code @ConfigMapping}.
     */
    interface NestedGroupMissingAnnotationConfigInterface {

        // Returns a group without the required annotation.
        UnannotatedConfigInterface nested();
    }

    /**
     * Interface whose {@code @ConfigMapping} prefix contains illegal characters.
     */
    interface InvalidPrefixCharsConfigInterface {
    }

    /**
     * Interface that inherits from two mapping interfaces with overlapping property names.
     */
    interface MultipleInheritanceConflictConfigInterface extends FirstParentConfigMappingInterface, SecondParentConfigMappingInterface {
    }

    /**
     * First parent for multiple‑inheritance conflict test.
     */
    interface FirstParentConfigMappingInterface {

        // @ConfigProperty(name = "common.prop")
        String common();
    }

    /**
     * Second parent for multiple‑inheritance conflict test.
     */
    interface SecondParentConfigMappingInterface {

        // @ConfigProperty(name = "common.prop")
        String common();
    }

//     interface LocalDummyConfig {
    }

    @BeforeEach
    void setupBeforeEach() {
        // An empty roots map is sufficient for the constructor – the mapping logic
        // will not be exercised because we stub {@code constructGroup}.
        Map<Class<?>, Set<String>> emptyRoots = Collections.emptyMap();
        // Create a real context (the constructor does not depend on the actual
        // content of the config when roots are empty) and then spy it.
        ConfigMappingContext realContext = new ConfigMappingContext(mockConfig, emptyRoots);
        contextSpy = spy(realContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        clearInvocations(contextSpy);
    }

    /**
     * Stubs {@code constructGroup} to return {@code value} when called with {@code type}.
     */
    private <T> void stubConstructGroupReturns(Class<T> type, T value) {
        doReturn(value).when(contextSpy).constructGroup(type);
    }

    /**
     * Stubs {@code constructGroup} to throw {@code throwable} when called with {@code type}.
     */
    private <T> void stubConstructGroupThrows(Class<T> type, Throwable throwable) {
        doThrow(throwable).when(contextSpy).constructGroup(type);
    }

    /**
     * Supplies the different exception scenarios described in the JSON test matrix.
     */
    private static Stream<Arguments> exceptionScenarios() {
        ConfigValidationException cvException = new ConfigValidationException(new ConfigValidationException.Problem[0]);
        return Stream.of(// Non‑interface argument – IllegalArgumentException
        Arguments.of(NonInterfaceClass.class, new IllegalArgumentException("Not an interface"), "Non‑interface class should cause IllegalArgumentException"), // Null argument – NullPointerException (no stubbing needed, method will NPE)
        Arguments.of(null, new NullPointerException(), "Null argument should cause NullPointerException"), // Interface missing @ConfigMapping – ConfigValidationException
        Arguments.of(UnannotatedConfigInterface.class, cvException, "Interface without @ConfigMapping should cause ConfigValidationException"), // Interface with empty prefix – ConfigValidationException
        Arguments.of(InvalidPrefixConfigInterface.class, cvException, "Interface with empty prefix should cause ConfigValidationException"), // Unsupported return type – ConfigValidationException
        Arguments.of(UnsupportedReturnTypeConfigInterface.class, cvException, "Method returning unsupported type should cause ConfigValidationException"), // Cyclic configuration mapping – ConfigValidationException
        Arguments.of(CyclicConfigInterface.class, cvException, "Cyclic config mapping should cause ConfigValidationException"), // Method with parameters – IllegalArgumentException
        Arguments.of(MethodWithParametersConfigInterface.class, new IllegalArgumentException("Methods must be no‑arg"), "Method with parameters should cause IllegalArgumentException"), // Duplicate property names – ConfigValidationException
        Arguments.of(DuplicatePropertyConfigInterface.class, cvException, "Duplicate property names should cause ConfigValidationException"), // Invalid default value – ConfigValidationException
        Arguments.of(InvalidDefaultValueConfigInterface.class, cvException, "Invalid @WithDefault value should cause ConfigValidationException"), // Nested group missing annotation – ConfigValidationException
        Arguments.of(NestedGroupMissingAnnotationConfigInterface.class, cvException, "Nested group without @ConfigMapping should cause ConfigValidationException"), // Invalid prefix characters – ConfigValidationException
        Arguments.of(InvalidPrefixCharsConfigInterface.class, cvException, "Invalid characters in prefix should cause ConfigValidationException"), // Multiple inheritance conflict – ConfigValidationException
        Arguments.of(MultipleInheritanceConflictConfigInterface.class, cvException, "Conflicting properties from multiple inheritance should cause ConfigValidationException"));
    }

    /**
     * Verifies that {@code constructRoot} delegates to {@code constructGroup}
     * and returns the exact object produced by that method.
     */
    @Test
    void constructRoot_shouldDelegateToConstructGroup_andReturnResult() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        // Define a dummy configuration interface. It does not need any methods;
        // it only serves as a type token for the generic method.
        interface LocalDummyConfig {
        }
        // Prepare a stub value that {@code constructGroup} will return.
        LocalDummyConfig stubGroup = mock(LocalDummyConfig.class);
        // Stub the package‑private method constructGroup on the spy.
        doReturn(stubGroup).when(contextSpy).constructGroup(LocalDummyConfig.class);
        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        LocalDummyConfig result = contextSpy.constructRoot(LocalDummyConfig.class);
        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        assertSame(stubGroup, result, "constructRoot should return the object produced by constructGroup");
        // Verify that constructGroup was invoked exactly once with the expected class.
        verify(contextSpy, times(1)).constructGroup(LocalDummyConfig.class);
    }

    /**
     * Pass a valid configuration‑mapping interface. {@code constructRoot} should
     * delegate to {@code constructGroup} and return the proxy produced by it.
     */
    @Test
    void constructRoot_validConfigMappingInterface_returnsProxy() {
        // GIVEN
        ValidConfigMappingInterface proxy = mock(ValidConfigMappingInterface.class);
        stubConstructGroupReturns(ValidConfigMappingInterface.class, proxy);
        // WHEN
        ValidConfigMappingInterface result = contextSpy.constructRoot(ValidConfigMappingInterface.class);
        // THEN
        assertSame(proxy, result, "The proxy returned by constructGroup must be returned unchanged");
        verify(contextSpy, times(1)).constructGroup(ValidConfigMappingInterface.class);
    }

    /**
     * Pass an interface that extends another {@code @ConfigMapping} interface.
     * The delegation behaviour is the same – we only need to ensure the call
     * reaches {@code constructGroup} and the returned proxy is propagated.
     */
    @Test
    void constructRoot_inheritedConfigMappingInterface_returnsProxy() {
        // GIVEN
        ChildConfigMappingInterface proxy = mock(ChildConfigMappingInterface.class);
        stubConstructGroupReturns(ChildConfigMappingInterface.class, proxy);
        // WHEN
        ChildConfigMappingInterface result = contextSpy.constructRoot(ChildConfigMappingInterface.class);
        // THEN
        assertSame(proxy, result);
        verify(contextSpy, times(1)).constructGroup(ChildConfigMappingInterface.class);
    }

    /**
     * A collection of scenarios where {@code constructGroup} is expected to throw
     * an exception. The test verifies that {@code constructRoot} does not swallow
     * or alter the exception.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionScenarios")
    void constructRoot_exceptionPropagation(Class<?> interfaceType, Throwable toThrow, String description) {
        // GIVEN
        stubConstructGroupThrows(interfaceType, toThrow);
        // WHEN / THEN
        Throwable thrown = assertThrows(toThrow.getClass(), () -> contextSpy.constructRoot(interfaceType), description);
        assertSame(toThrow, thrown, "The same exception instance should be propagated");
        verify(contextSpy, times(1)).constructGroup(interfaceType);
    }
}