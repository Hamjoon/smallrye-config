package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_typeOfParameter_Test {

    /**
     * A tiny configuration interface used only for reflective type extraction.
     */
    private interface SampleConfig {

        List<String> getStringList();

        Map<String, Integer> getStringIntegerMap();

        List<? extends Number> getNumberList();

        String getString();

        Integer[] getIntArray();
    }

    @Nested
    @DisplayName("Parameterized Type Cases")
    class ParameterizedTypeCases {

        static Stream<Arguments> parameterizedTypeProvider() throws Exception {
            // List<String> – first argument (index 0) should be String
            AnnotatedParameterizedType listStringType = (AnnotatedParameterizedType) returnType("getStringList");
            AnnotatedType listStringArg0 = listStringType.getAnnotatedActualTypeArguments()[0];
            // Map<String,Integer> – second argument (index 1) should be Integer
            AnnotatedParameterizedType mapStringIntType = (AnnotatedParameterizedType) returnType("getStringIntegerMap");
            AnnotatedType mapStringIntArg1 = mapStringIntType.getAnnotatedActualTypeArguments()[1];
            // List<? extends Number> – first argument (index 0) is a wildcard
            AnnotatedParameterizedType listWildcardType = (AnnotatedParameterizedType) returnType("getNumberList");
            AnnotatedType listWildcardArg0 = listWildcardType.getAnnotatedActualTypeArguments()[0];
            return Stream.of(Arguments.of(listStringType, 0, listStringArg0, "List<String> – index 0 should return String"), Arguments.of(mapStringIntType, 1, mapStringIntArg1, "Map<String,Integer> – index 1 should return Integer"), Arguments.of(listWildcardType, 0, listWildcardArg0, "List<? extends Number> – index 0 should return the wildcard"));
        }

        @ParameterizedTest(name = "{3}")
        @MethodSource("parameterizedTypeProvider")
        void shouldReturnAnnotatedArgumentWhenParameterizedType(AnnotatedParameterizedType type, int index, AnnotatedType expected, String description) {
            // Act
            AnnotatedType result = ConfigMappingInterface.typeOfParameter(type, index);
            // Assert
            assertSame(expected, result, () -> "Expected the annotated argument at index " + index + " to be returned");
            // Verify that the underlying method was consulted exactly once
            verify(type, times(1)).getAnnotatedActualTypeArguments();
        }
    }

    @Nested
    @DisplayName("Non‑Parameterized Types")
    class NonParameterizedCases {

        @Test
        @DisplayName("Plain class type – should be returned unchanged")
        void shouldReturnOriginalWhenPlainClass() throws Exception {
            // Arrange
            // returns String
            AnnotatedType plainType = returnType("getString");
            // Act
            AnnotatedType result = ConfigMappingInterface.typeOfParameter(plainType, 0);
            // Assert
            assertSame(plainType, result, "When the supplied type is not parameterized the original instance must be returned");
        }

        @Test
        @DisplayName("Array type – should be returned unchanged")
        void shouldReturnOriginalWhenArrayType() throws Exception {
            // Arrange
            // returns Integer[]
            AnnotatedArrayType arrayType = (AnnotatedArrayType) returnType("getIntArray");
            // Act
            AnnotatedType result = ConfigMappingInterface.typeOfParameter(arrayType, 5);
            // Assert
            assertSame(arrayType, result, "Array types are not parameterized; the method must return the original instance");
        }
    }

    @Nested
    @DisplayName("Invalid Index Cases")
    class InvalidIndexCases {

        @Test
        @DisplayName("Index larger than available arguments – should throw ArrayIndexOutOfBoundsException")
        void shouldThrowWhenIndexTooLarge() throws Exception {
            // Arrange
            AnnotatedParameterizedType listStringType = (AnnotatedParameterizedType) returnType("getStringList");
            // Act & Assert
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(listStringType, 2), "Accessing an out‑of‑range index must propagate ArrayIndexOutOfBoundsException");
        }

        @Test
        @DisplayName("Negative index – should also throw ArrayIndexOutOfBoundsException")
        void shouldThrowWhenIndexNegative() throws Exception {
            // Arrange
            AnnotatedParameterizedType mapType = (AnnotatedParameterizedType) returnType("getStringIntegerMap");
            // Act & Assert
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(mapType, -1), "A negative index must result in ArrayIndexOutOfBoundsException");
        }
    }

    @Nested
    @DisplayName("Null Input Cases")
    class NullInputCases {

        @Test
        @DisplayName("Null type with any index – should return null")
        void shouldReturnNullWhenTypeIsNull() {
            // Act
            AnnotatedType result = ConfigMappingInterface.typeOfParameter((AnnotatedType) null, 0);
            // Assert
            assertNull(result, "When the supplied AnnotatedType is null the method must return null");
        }

        @Test
        @DisplayName("Null type with negative index – should still return null")
        void shouldReturnNullWhenTypeIsNullAndIndexNegative() {
            // Act
            AnnotatedType result = ConfigMappingInterface.typeOfParameter((AnnotatedType) null, -3);
            // Assert
            assertNull(result, "Null input must be returned unchanged regardless of the index value");
        }
    }

    /**
     * Returns the {@link AnnotatedType} that represents the return type of the given method.
     */
    private static AnnotatedType returnType(String methodName) throws NoSuchMethodException {
        Method m = SampleConfig.class.getMethod(methodName);
        return m.getAnnotatedReturnType();
    }

    /**
     * When the supplied {@link AnnotatedType} is an {@link AnnotatedParameterizedType},
     * the method must return the annotated type argument at the requested index.
     */
    @Test
    void shouldReturnAnnotatedArgumentWhenParameterizedType() {
        // Arrange
        AnnotatedParameterizedType paramType = mock(AnnotatedParameterizedType.class);
        AnnotatedType firstArg = mock(AnnotatedType.class);
        AnnotatedType secondArg = mock(AnnotatedType.class);
        AnnotatedType[] args = new AnnotatedType[] { firstArg, secondArg };
        when(paramType.getAnnotatedActualTypeArguments()).thenReturn(args);
        // Act
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(paramType, 1);
        // Assert
        assertSame(secondArg, result, "The method should return the second argument of the parameterized type");
        // Verify that the mock was queried exactly once
        verify(paramType, times(1)).getAnnotatedActualTypeArguments();
    }

    /**
     * When the supplied {@link AnnotatedType} is **not** an {@link AnnotatedParameterizedType},
     * the method must return the original instance unchanged.
     */
    @Test
    void shouldReturnOriginalWhenNotParameterizedType() {
        // Arrange
        AnnotatedType simpleType = mock(AnnotatedType.class);
        // Act
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(simpleType, 0);
        // Assert
        assertSame(simpleType, result, "The method should return the original type when it is not parameterized");
        // No interaction with getAnnotatedActualTypeArguments should happen
        verifyNoMoreInteractions(simpleType);
    }

    /**
     * The method does not guard the index argument; an out‑of‑range index should
     * propagate the {@link ArrayIndexOutOfBoundsException} thrown by the underlying array.
     */
    @Test
    void shouldPropagateArrayIndexOutOfBoundsWhenIndexInvalid() {
        // Arrange
        AnnotatedParameterizedType paramType = mock(AnnotatedParameterizedType.class);
        AnnotatedType onlyArg = mock(AnnotatedType.class);
        when(paramType.getAnnotatedActualTypeArguments()).thenReturn(new AnnotatedType[] { onlyArg });
        // Act & Assert
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(paramType, 5), "An invalid index should cause ArrayIndexOutOfBoundsException");
    }

    @Test
    @DisplayName("Wildcard parameterized type – returns the wildcard AnnotatedType")
    void shouldReturnWildcardAnnotatedType() throws Exception {
        // Arrange
        AnnotatedParameterizedType listWildcardType = (AnnotatedParameterizedType) returnType("getNumberList");
        AnnotatedType expectedWildcard = listWildcardType.getAnnotatedActualTypeArguments()[0];
        // Act
        AnnotatedType result = ConfigMappingInterface.typeOfParameter(listWildcardType, 0);
        // Assert
        assertSame(expectedWildcard, result, "The method must return the AnnotatedType that describes the wildcard argument");
    }
}
