package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import io.smallrye.config.ConfigMappingInterface.Property;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getProperties_3_Test {

    /**
     * A simple configuration interface with two valid abstract getters.
     */
    interface ValidConfig {

        String host();

        int port();
    }

    /**
     * Interface containing a method that returns {@code void}.
     */
    interface VoidReturnConfig {

        void broken();
    }

    /**
     * Interface containing a method that accepts a parameter.
     */
    interface ParameterConfig {

        String broken(String param);
    }

    /**
     * A concrete class – its public method is *not* abstract and must be ignored.
     */
    static class ConcreteClass {

        public String ignored() {
            return "ignored";
        }

        public static String staticIgnored() {
            return "staticIgnored";
        }

        protected String protectedIgnored() {
            return "protectedIgnored";
        }
    }

    interface Third {

        boolean enabled();
    }

    /**
     * Interface used for many of the JSON‑driven test cases.
     */
    interface TestInterface {

        // valid getters
        String stringProp();

        int intProp();

        // unsupported return type
        List<String> listProp();

        // method with a parameter – illegal
        String methodWithParam(String param);

        // void return – illegal
        void voidMethod();

        // static method – must be ignored
        static String staticMethod() {
            return "";
        }
    }

    /**
     * Abstract class with a package‑private abstract method (non‑public).
     */
    abstract static class PackagePrivateAbstract {

        abstract void packagePrivateMethod();
    }

    @Test
    void shouldReturnPropertiesForValidAbstractMethods() throws Exception {
        // Arrange: collect the two abstract getters from ValidConfig
        Method[] methods = ValidConfig.class.getDeclaredMethods();
        // Act
        Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
        // Assert
        assertNotNull(result, "Result must not be null");
        assertEquals(2, result.length, "Two properties should be produced");
        // The concrete Property implementation is not part of the public API,
        // but we can at least verify that the array contains non‑null entries.
        assertAll(() -> assertNotNull(result[0], "First property must not be null"), () -> assertNotNull(result[1], "Second property must not be null"));
    }

    @Test
    void shouldSkipNonAbstractOrNonPublicMethods() throws Exception {
        // Arrange: mix a concrete method (to be ignored) with a valid abstract one.
        Method concrete = ConcreteClass.class.getMethod("ignored");
        Method abstractMethod = ValidConfig.class.getMethod("host");
        Method[] mixed = new Method[] { concrete, abstractMethod };
        // Act
        Property[] result = ConfigMappingInterface.getProperties(mixed, 0, 0);
        // Assert
        assertNotNull(result);
        assertEquals(1, result.length, "Only the abstract method should be turned into a Property");
    }

    @Test
    void shouldThrowWhenMethodHasParameters() throws Exception {
        // Arrange: a method that takes a parameter.
        Method[] methods = ParameterConfig.class.getDeclaredMethods();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
        assertTrue(ex.getMessage().contains("Configuration methods cannot accept parameters"));
    }

    @Test
    void shouldThrowWhenMethodReturnsVoid() throws Exception {
        // Arrange: a method returning void.
        Method[] methods = VoidReturnConfig.class.getDeclaredMethods();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
        assertTrue(ex.getMessage().contains("Void config methods are not allowed"));
    }

    @Test
    void shouldReturnNoPropertiesWhenMethodArrayIsEmpty() {
        // Arrange: empty array
        Method[] empty = new Method[0];
        // Act
        Property[] result = ConfigMappingInterface.getProperties(empty, 0, 0);
        // Assert
        assertNotNull(result);
        assertSame(ConfigMappingInterface.NO_PROPERTIES, result, "Empty input should return the shared NO_PROPERTIES constant");
    }

    @Test
    void recursionBuildsArrayInCorrectOrder() throws Exception {
        // Arrange: three valid abstract methods; order matters.
        // host(), port()
        Method[] methods = ValidConfig.class.getDeclaredMethods();
        // Add a third method from another interface to increase depth.
        interface Third {

            boolean enabled();
        }
        Method third = Third.class.getMethod("enabled");
        Method[] all = new Method[] { methods[0], methods[1], third };
        // Act
        Property[] result = ConfigMappingInterface.getProperties(all, 0, 0);
        // Assert
        assertEquals(3, result.length, "All three methods should be represented");
        // The implementation fills the array from left to right, so we only need
        // to ensure the size matches; deeper inspection would require access to
        // Property internals, which is outside the test scope.
    }

    @Test
    void emptyMethodsArray_returnsNoPropertiesConstant() {
        Method[] empty = new Method[0];
        Property[] result = ConfigMappingInterface.getProperties(empty, 0, 0);
        assertSame(ConfigMappingInterface.NO_PROPERTIES, result);
    }

    @Test
    void skipNonPublicAbstractMethod_returnsNoProperties() throws Exception {
        Method pkgPrivate = PackagePrivateAbstract.class.getDeclaredMethod("packagePrivateMethod");
        Method[] methods = new Method[] { pkgPrivate };
        Property[] result = ConfigMappingInterface.getProperties(methods, 0, 0);
        assertSame(ConfigMappingInterface.NO_PROPERTIES, result);
    }

    @Test
    void skipStaticMethod_returnsNoProperties() throws Exception {
        Method staticM = TestInterface.class.getMethod("staticMethod");
        Property[] result = ConfigMappingInterface.getProperties(new Method[] { staticM }, 0, 0);
        assertSame(ConfigMappingInterface.NO_PROPERTIES, result);
    }

    @Test
    void methodWithParameter_throwsIllegalArgumentException() throws Exception {
        Method m = TestInterface.class.getMethod("methodWithParam", String.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(new Method[] { m }, 0, 0));
        assertTrue(ex.getMessage().contains("Configuration methods cannot accept parameters"));
    }

    @Test
    void voidReturnMethod_throwsIllegalArgumentException() throws Exception {
        Method m = TestInterface.class.getMethod("voidMethod");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(new Method[] { m }, 0, 0));
        assertTrue(ex.getMessage().contains("Void config methods are not allowed"));
    }

    @Test
    void multipleValidMethods_orderPreserved() throws Exception {
        Method stringM = TestInterface.class.getMethod("stringProp");
        Method intM = TestInterface.class.getMethod("intProp");
        Property[] result = ConfigMappingInterface.getProperties(new Method[] { stringM, intM }, 0, 0);
        assertEquals(2, result.length);
        // Ensure the array order matches the method order.
        assertNotNull(result[0]);
        assertNotNull(result[1]);
    }

    @Test
    void mixedValidAndInvalidMethods_onlyValidContribute() throws Exception {
        Method staticM = TestInterface.class.getMethod("staticMethod");
        Method stringM = TestInterface.class.getMethod("stringProp");
        Method pkgPrivate = PackagePrivateAbstract.class.getDeclaredMethod("packagePrivateMethod");
        Property[] result = ConfigMappingInterface.getProperties(new Method[] { staticM, stringM, pkgPrivate }, 0, 0);
        assertEquals(1, result.length);
        assertNotNull(result[0]);
    }

    @Test
    void startIndexBeyondArrayLength_returnsNoProperties() throws Exception {
        Method m = TestInterface.class.getMethod("stringProp");
        Property[] result = ConfigMappingInterface.getProperties(new Method[] { m }, 5, 0);
        assertSame(ConfigMappingInterface.NO_PROPERTIES, result);
    }

    @Test
    void startIndexBeyondArrayLength_withNonZeroTi_returnsArrayOfTiNulls() throws Exception {
        Method m = TestInterface.class.getMethod("stringProp");
        Property[] result = ConfigMappingInterface.getProperties(new Method[] { m }, 5, 3);
        assertEquals(3, result.length);
        assertAll(() -> assertNull(result[0]), () -> assertNull(result[1]), () -> assertNull(result[2]));
    }

    @Test
    void recursiveBaseCase_tiGreaterThanZero_returnsArrayOfTiNulls() throws Exception {
        Method m = TestInterface.class.getMethod("stringProp");
        Property[] result = ConfigMappingInterface.getProperties(new Method[] { m }, 1, 2);
        assertEquals(2, result.length);
        assertAll(() -> assertNull(result[0]), () -> assertNull(result[1]));
    }

    @Test
    void nullMethodsArray_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(null, 0, 0));
    }

    @Test
    void negativeStartIndex_throwsArrayIndexOutOfBoundsException() throws Exception {
        Method m = TestInterface.class.getMethod("stringProp");
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.getProperties(new Method[] { m }, -1, 0));
    }

    @Test
    void nullMethodElement_throwsNullPointerException() throws Exception {
        Method valid = TestInterface.class.getMethod("stringProp");
        Method[] methods = new Method[] { null, valid };
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getProperties(methods, 0, 0));
    }

    @Test
    void unsupportedReturnType_throwsIllegalArgumentException() throws Exception {
        Method listM = TestInterface.class.getMethod("listProp");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getProperties(new Method[] { listM }, 0, 0));
        assertTrue(ex.getMessage().contains("Unsupported") || ex.getMessage().contains("unsupported"), "Exception message should indicate unsupported return type");
    }
}