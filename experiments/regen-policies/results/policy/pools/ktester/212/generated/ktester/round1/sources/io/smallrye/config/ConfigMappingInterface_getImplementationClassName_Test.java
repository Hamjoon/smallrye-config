import static org.junit.jupiter.api.Assertions.*;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getImplementationClassName_Test {

    // empty – only used for its Class object
    private static class Dummy {
    }

    /**
     * Simple user‑defined class for the "standard class names" group.
     */
    private static class MyConfig {
    }

    /**
     * Outer class containing an inner class – used to test binary names with '$'.
     */
    private static class Outer {

        private static class Inner {
        }
    }

    private static class Inner {
    }

//     private static class Inner {
    }

    /**
     * Class whose binary name already contains "$$".
     */
    private static class Foo$$Bar {
    }

    /**
     * Class that already ends with the implementation suffix.
     */
    private static class Foo$$CMImpl {
    }

    static Stream<Arguments> standardClassNamesProvider() {
        // regular top‑level class and a user‑defined class in this test suite
        return Stream.of(Arguments.of(String.class, String.class.getName() + "$$CMImpl"), Arguments.of(ConfigMappingInterface_getImplementationClassName_Test.MyConfig.class, ConfigMappingInterface_getImplementationClassName_Test.MyConfig.class.getName() + "$$CMImpl"));
    }

    static Stream<Arguments> edgeCaseClassNamesProvider() {
        // inner class – binary name contains '$'
        // array of reference type
        // primitive type
        return Stream.of(Arguments.of(ConfigMappingInterface_getImplementationClassName_Test.Outer.Inner.class, ConfigMappingInterface_getImplementationClassName_Test.Outer.Inner.class.getName() + "$$CMImpl"), Arguments.of(String[].class, "[Ljava.lang.String;$$CMImpl"), Arguments.of(int.class, "int$$CMImpl"));
    }

    static Stream<Arguments> additionalArrayTypesProvider() {
        return Stream.of(Arguments.of(int[].class, "[I$$CMImpl"), Arguments.of(double[][].class, "[[D$$CMImpl"), Arguments.of(List[].class, "[Ljava.util.List;$$CMImpl"));
    }

    static Stream<Arguments> existingDollarDollarProvider() {
        // name already contains "$$"
        // name already ends with the implementation suffix
        return Stream.of(Arguments.of(ConfigMappingInterface_getImplementationClassName_Test.Foo$$Bar.class, ConfigMappingInterface_getImplementationClassName_Test.Foo$$Bar.class.getName() + "$$CMImpl"), Arguments.of(ConfigMappingInterface_getImplementationClassName_Test.Foo$$CMImpl.class, ConfigMappingInterface_getImplementationClassName_Test.Foo$$CMImpl.class.getName() + "$$CMImpl"));
    }

    static Stream<Arguments> enumAndInterfaceProvider() {
        // enum type
        // inner interface of a JDK class
        return Stream.of(Arguments.of(DayOfWeek.class, DayOfWeek.class.getName() + "$$CMImpl"), Arguments.of(Map.Entry.class, Map.Entry.class.getName() + "$$CMImpl"));
    }

//     @Test
//     void shouldAppendSuffixToSimpleClassName() {
//         // GIVEN
//         Class<?> type = String.class;
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals("java.lang.String$$CMImpl", implName);
//         assertTrue(implName.endsWith("$$CMImpl"));
//         assertEquals(type.getName().length() + 8, implName.length());
//     }

//     @Test
//     void shouldAppendSuffixToUserDefinedClass() {
//         // GIVEN
//         Class<?> type = ConfigMappingInterface_getImplementationClassName_Test.Dummy.class;
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals(ConfigMappingInterface_getImplementationClassName_Test.Dummy.class.getName() + "$$CMImpl", implName);
//     }

//     @Test
//     void shouldHandleArrayClassNames() {
//         // GIVEN
//         // name is "[Ljava.lang.String;"
//         Class<?> type = String[].class;
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals("[Ljava.lang.String;$$CMImpl", implName);
//         assertTrue(implName.startsWith("["));
//         assertTrue(implName.endsWith("$$CMImpl"));
//     }

//     @Test
//     void shouldThrowNPEWhenTypeIsNull() {
//         // GIVEN
//         Class<?> type = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getImplementationClassName(type));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={0}")
//     @MethodSource("standardClassNamesProvider")
//     void shouldAppendSuffixToStandardClassNames(Class<?> type, String expected) {
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals(expected, implName, "Implementation name does not match expected value");
//         assertTrue(implName.endsWith("$$CMImpl"), "Implementation name must end with $$CMImpl");
//         assertEquals(type.getName().length() + 8, implName.length(), "Implementation name length should be original name length + 8");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={0}")
//     @MethodSource("edgeCaseClassNamesProvider")
//     void shouldHandleEdgeCaseClassNames(Class<?> type, String expected) {
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals(expected, implName);
//         assertTrue(implName.endsWith("$$CMImpl"));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={0}")
//     @MethodSource("additionalArrayTypesProvider")
//     void shouldAppendSuffixToVariousArrayTypes(Class<?> type, String expected) {
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals(expected, implName);
//         assertTrue(implName.endsWith("$$CMImpl"));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={0}")
//     @MethodSource("existingDollarDollarProvider")
//     void shouldAppendSuffixEvenWhenNameContainsDollarDollar(Class<?> type, String expected) {
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals(expected, implName);
//         assertTrue(implName.endsWith("$$CMImpl"));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] type={0}")
//     @MethodSource("enumAndInterfaceProvider")
//     void shouldAppendSuffixToEnumAndInterfaceTypes(Class<?> type, String expected) {
//         // WHEN
//         String implName = ConfigMappingInterface.getImplementationClassName(type);
//         // THEN
//         assertEquals(expected, implName);
//         assertTrue(implName.endsWith("$$CMImpl"));
//     }
}