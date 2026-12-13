package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getClassName_Test {

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
    interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Static inner interface – name should contain a dollar sign.
     */
    interface NestedConfig {

        String nested();
    }

    /**
     * Second level nesting.
     */
    interface InnerConfig {

        String inner();

        /**
         * Deeply nested static interface – three‑level hierarchy.
         */
        interface DeepNestedConfig {

            String deep();
        }
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Static inner interface – name should contain a dollar sign.
     */
//     interface NestedConfig {

        String nested();
    }

    /**
     * Second level nesting.
     */
//     interface InnerConfig {

        String inner();

        /**
         * Deeply nested static interface – three‑level hierarchy.
         */
        interface DeepNestedConfig {

            String deep();
        }
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Static top‑level inner interface – name should contain a dollar sign.
     */
//     interface NestedConfig {

        String nested();
    }

    /**
     * Second level nesting.
     */
//     interface InnerConfig {

        String inner();

        /**
         * Deeply nested static interface – three‑level hierarchy.
         */
        interface DeepNestedConfig {

            String deep();
        }
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    interface FirstConfig {
    }

    interface SecondConfig {
    }

//     interface FirstConfig {
    }

//     interface SecondConfig {
    }

    /**
     * Static inner interface – name should contain a dollar sign.
     */
//     interface NestedConfig {

        String nested();
    }

    /**
     * Second‑level nesting.
     */
//     interface InnerConfig {

        String inner();

        /**
         * Deeply nested static interface – three‑level hierarchy.
         */
        interface DeepNestedConfig {

            String deep();
        }
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Static inner interface – name should contain a dollar sign.
     */
//     interface NestedConfig {

        String nested();
    }

    /**
     * Second‑level nesting.
     */
//     interface InnerConfig {

        String inner();

        /**
         * Deeply nested static interface – three‑level hierarchy.
         */
        interface DeepNestedConfig {

            String deep();
        }
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Simple top‑level interfaces used in a few tests.
     */
//     interface FirstConfig {
    }

//     interface SecondConfig {
    }

//     interface FirstConfig {
    }

//     interface SecondConfig {
    }

//     interface FirstConfig {
    }

//     interface SecondConfig {
    }

    /**
     * Simple marker interface used only for testing.
     */
    interface DummyConfig {

        String foo();
    }

    /**
     * Simple top‑level configuration interface.
     */
    interface SimpleConfig {

        String foo();
    }

    /**
     * Another top‑level interface to verify distinct names.
     */
    interface AnotherConfig {

        String bar();
    }

    /**
     * Interface that extends another one – inheritance must not affect naming.
     */
    interface BaseConfig {

        String base();
    }

    /**
     * Sub‑interface extending {@link BaseConfig}.
     */
    interface SubConfig extends BaseConfig {

        String sub();
    }

    /**
     * Generic configuration interface – type parameters are ignored for naming.
     */
    interface GenericConfig<T> {

        T value();
    }

    /**
     * Outer interface containing static nested interfaces.
     */
    interface OuterConfig {

        String outer();

        /**
         * Static inner interface – name should contain a dollar sign.
         */
        interface NestedConfig {

            String nested();
        }

        /**
         * Second‑level nesting.
         */
        interface InnerConfig {

            String inner();

            /**
             * Deeply nested static interface – three‑level hierarchy.
             */
            interface DeepNestedConfig {

                String deep();
            }
        }
    }

    /**
     * Static inner interface – name should contain a dollar sign.
     */
//     interface NestedConfig {

        String nested();
    }

    /**
     * Second‑level nesting.
     */
//     interface InnerConfig {

        String inner();

        /**
         * Deeply nested static interface – three‑level hierarchy.
         */
        interface DeepNestedConfig {

            String deep();
        }
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Static inner interface – name should contain a dollar sign.
     */
//     interface NestedConfig {

        String nested();
    }

    /**
     * Second‑level nesting.
     */
//     interface InnerConfig {

        String inner();

        /**
         * Deeply nested static interface – three‑level hierarchy.
         */
        interface DeepNestedConfig {

            String deep();
        }
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Deeply nested static interface – three‑level hierarchy.
     */
//     interface DeepNestedConfig {

        String deep();
    }

    /**
     * Two interfaces with the same simple name but different enclosing types (simulating package collision).
     */
    interface DuplicateName {

        String first();
    }

    /**
     * Same simple name, different enclosing type.
     */
    interface DuplicateNameAlt {

        String second();
    }

    /**
     * Simple top‑level interfaces used in a few tests.
     */
//     interface FirstConfig {
    }

    /**
     * Simple top‑level interfaces used in a few tests.
     */
//     interface SecondConfig {
    }

//     interface FirstConfig {
    }

//     interface SecondConfig {
    }

    private static Stream<Class<?>> simpleInterfaceProvider() {
        return Stream.of(SimpleConfig.class, AnotherConfig.class, SubConfig.class);
    }

    /**
     * Verify that {@code getClassName()} returns the implementation class name
     * calculated by {@code getImplementationClassName(Class)}.
     */
    @Test
    void classNameMatchesImplementationName() {
        String expected = ConfigMappingInterface.getImplementationClassName(DummyConfig.class);
        ConfigMappingInterface cmi = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        String actual = cmi.getClassName();
        assertNotNull(actual, "className should never be null");
        assertEquals(expected, actual, "The className should match the implementation class name");
    }

    /**
     * Ensure that different interface types produce different implementation class names.
     */
    @Test
    void differentInterfacesYieldDifferentNames() {
        interface FirstConfig {
        }
        interface SecondConfig {
        }
        ConfigMappingInterface first = new ConfigMappingInterface(FirstConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        ConfigMappingInterface second = new ConfigMappingInterface(SecondConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertNotEquals(first.getClassName(), second.getClassName(), "Implementation class names for different interfaces should differ");
    }

    /**
     * Group: Simple Interface
     *
     * Verify that {@code getClassName()} returns the same value as the static helper
     * {@code getImplementationClassName(Class)} when the interface is obtained via
     * {@code getConfigurationInterface(Class)}.
     */
    @Test
    void simpleInterface_classNameMatchesHelper() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String expected = ConfigMappingInterface.getImplementationClassName(SimpleConfig.class);
        assertEquals(expected, cmi.getClassName(), "Implementation class name should match the helper calculation");
    }

    /**
     * Group: Nested Interface
     *
     * Ensure that a static inner interface yields a class name that contains the
     * enclosing class name separated by a dollar sign.
     */
    @Test
    void nestedInterface_nameContainsDollarSign() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(OuterConfig.NestedConfig.class);
        String expected = ConfigMappingInterface.getImplementationClassName(OuterConfig.NestedConfig.class);
        assertEquals(expected, cmi.getClassName(), "Nested interface implementation name should match helper");
        assertTrue(cmi.getClassName().contains("$"), "Implementation name of a nested interface must contain a '$' separator");
    }

    /**
     * Group: Repeated Calls
     *
     * Verify that successive calls to {@code getClassName()} return the same
     * {@link String} value (immutability of the field).
     */
    @Test
    void repeatedCalls_returnIdenticalString() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String first = cmi.getClassName();
        String second = cmi.getClassName();
        String third = cmi.getClassName();
        assertEquals(first, second, "Second call should return an equal string");
        assertEquals(first, third, "Third call should return an equal string");
        // The implementation caches the value, so reference equality is also expected.
        assertSame(first, second, "String instances should be the same (cached)");
        assertSame(first, third, "String instances should be the same (cached)");
    }

    /**
     * Group: Null Interface Type Handling (indirect)
     *
     * The factory method must reject a {@code null} argument.
     */
    @Test
    void nullInterfaceType_throwsException() {
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getConfigurationInterface(null), "Calling getConfigurationInterface(null) should throw NPE");
    }

    /**
     * Group: Interface Inheritance
     *
     * Verify that inheritance does not affect the generated implementation class name.
     */
    @Test
    void interfaceInheritance_nameBasedOnlyOnActualInterface() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SubConfig.class);
        String expected = ConfigMappingInterface.getImplementationClassName(SubConfig.class);
        assertEquals(expected, cmi.getClassName(), "Implementation name must be based solely on the concrete interface type");
    }

    /**
     * Group: Deeply Nested Interface
     *
     * Verify that a two‑level nested static interface yields a name with the correct
     * dollar‑sign hierarchy.
     */
    @Test
    void deeplyNestedInterface_nameReflectsHierarchy() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(OuterConfig.InnerConfig.DeepNestedConfig.class);
        String expected = ConfigMappingInterface.getImplementationClassName(OuterConfig.InnerConfig.DeepNestedConfig.class);
        assertEquals(expected, cmi.getClassName(), "Deeply nested interface implementation name should match helper");
        assertTrue(cmi.getClassName().contains("$InnerConfig$DeepNestedConfig"), "Implementation name must contain the full nested hierarchy");
    }

    /**
     * Group: Different Interfaces Produce Different ClassNames
     *
     * Two unrelated top‑level interfaces must yield distinct implementation class names.
     */
    @Test
    void differentTopLevelInterfaces_haveDistinctNames() {
        ConfigMappingInterface simple = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface another = ConfigMappingInterface.getConfigurationInterface(AnotherConfig.class);
        assertNotEquals(simple.getClassName(), another.getClassName(), "Implementation class names for different interfaces should differ");
    }

    /**
     * Group: ClassName Immutability After Other Calls
     *
     * Ensure that invoking other metadata methods does not change the cached class name.
     */
    @Test
    void classNameUnchangedAfterOtherMetadataCalls() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        String before = cmi.getClassName();
        // Invoke a variety of other methods – they should not affect the className field.
        cmi.getProperties();
        cmi.getNames();
        cmi.getNested();
        String after = cmi.getClassName();
        assertSame(before, after, "className must remain the same object after other method calls");
    }

    /**
     * Group: Generic Interface Handling
     *
     * Verify that a generic interface produces the same implementation name as the helper,
     * confirming that type parameters are ignored.
     */
    @Test
    void genericInterface_nameIgnoresTypeParameters() {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(GenericConfig.class);
        String expected = ConfigMappingInterface.getImplementationClassName(GenericConfig.class);
        assertEquals(expected, cmi.getClassName(), "Generic interface name should be based on raw type, not on type arguments");
    }

    /**
     * Group: Package Name Collision
     *
     * Two interfaces with the same simple name but different enclosing types (simulating
     * different packages) must produce different implementation class names.
     */
    @Test
    void sameSimpleNameDifferentEnclosingTypes_haveDistinctNames() {
        ConfigMappingInterface first = ConfigMappingInterface.getConfigurationInterface(DuplicateName.class);
        ConfigMappingInterface second = ConfigMappingInterface.getConfigurationInterface(DuplicateNameAlt.class);
        assertNotEquals(first.getClassName(), second.getClassName(), "Interfaces with identical simple names but different fully‑qualified names must have distinct implementation class names");
    }

    /**
     * Parameterized test that each supplied interface yields a non‑null, non‑empty class name
     * that matches the static helper method.
     */
    @ParameterizedTest
    @MethodSource("simpleInterfaceProvider")
    void eachInterface_producesValidClassName(Class<?> iface) {
        ConfigMappingInterface cmi = ConfigMappingInterface.getConfigurationInterface(iface);
        String expected = ConfigMappingInterface.getImplementationClassName(iface);
        assertNotNull(cmi.getClassName(), "className must not be null");
        assertFalse(cmi.getClassName().isEmpty(), "className must not be empty");
        assertEquals(expected, cmi.getClassName(), () -> "Implementation name for " + iface.getName() + " should match helper");
    }
}