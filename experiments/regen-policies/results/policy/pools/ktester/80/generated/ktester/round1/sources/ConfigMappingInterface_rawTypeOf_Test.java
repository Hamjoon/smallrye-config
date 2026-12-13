package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_rawTypeOf_Test {

    /**
     * Helper class that contains fields with the generic signatures we need for the tests.
     */
    private static class Dummy {

        // ParameterizedType
        List<String> list;

        // GenericArrayType
        List<String>[] genericArray;

        // WildcardType (upper bound)
        List<? extends Number> wildcardExtends;

        // WildcardType (implicit Object bound)
        List<?> wildcardUnbounded;

        // primitive Class
        int primitive;

        // primitive array Class
        int[] primitiveArray;
    }

    /**
     * Helper class for Map tests.
     */
    private static class DummyMapClass {

        // ParameterizedType (Map)
        Map<String, Integer> map;
    }

    /**
     * Helper class for wildcard array tests.
     */
    private static class DummyWildcardArrayClass {

        // GenericArrayType whose component is a WildcardType
        List<? extends CharSequence>[] arr;
    }

    /**
     * Helper generic class used to obtain a {@link TypeVariable}.
     */
    private static class GenericClass<T> {

        T value;
    }

    private static Stream<Arguments> provideJsonCases() throws NoSuchFieldException {
        // 1. Class – String
        Arguments a1 = Arguments.of(String.class, String.class);
        // 2. ParameterizedType – List<String>
        Field fList = Dummy.class.getDeclaredField("list");
        Arguments a2 = Arguments.of(fList.getGenericType(), List.class);
        // 3. GenericArrayType – List<String>[]
        Field fArray = Dummy.class.getDeclaredField("genericArray");
        Arguments a3 = Arguments.of(fArray.getGenericType(), Array.newInstance(List.class, 0).getClass());
        // 4. Wildcard upper bound – ? extends Number
        Field fWildcard = Dummy.class.getDeclaredField("wildcardExtends");
        WildcardType wcExt = (WildcardType) ((ParameterizedType) fWildcard.getGenericType()).getActualTypeArguments()[0];
        Arguments a4 = Arguments.of(wcExt, Number.class);
        // 5. Wildcard with null upper bounds – custom mock
        WildcardType wcNull = Mockito.mock(WildcardType.class);
        Mockito.when(wcNull.getUpperBounds()).thenReturn(null);
        Arguments a5 = Arguments.of(wcNull, Object.class);
        // 6. TypeVariable – GenericClass<T>.value (unsupported)
        Field fValue = GenericClass.class.getDeclaredField("value");
        TypeVariable<?> tv = (TypeVariable<?>) fValue.getGenericType();
        Arguments a6 = Arguments.of(tv, RuntimeException.class);
        // 7. Primitive int
        Arguments a7 = Arguments.of(int.class, int.class);
        // 8. Primitive array int[]
        Arguments a8 = Arguments.of(int[].class, int[].class);
        // 9. Map<String,Integer>
        Field fMap = DummyMapClass.class.getDeclaredField("map");
        Arguments a9 = Arguments.of(fMap.getGenericType(), Map.class);
        // 10. GenericArray with wildcard component – List<? extends CharSequence>[]
        Field fWildcardArr = DummyWildcardArrayClass.class.getDeclaredField("arr");
        Arguments a10 = Arguments.of(fWildcardArr.getGenericType(), Array.newInstance(CharSequence.class, 0).getClass());
        // 11. null Type
        Arguments a11 = Arguments.of(null, RuntimeException.class);
        // 12. ParameterizedType with null raw type
        ParameterizedType ptNull = Mockito.mock(ParameterizedType.class);
        Mockito.when(ptNull.getRawType()).thenReturn(null);
        Arguments a12 = Arguments.of(ptNull, RuntimeException.class);
        // 13. GenericArrayType with null component
        GenericArrayType gaNull = Mockito.mock(GenericArrayType.class);
        Mockito.when(gaNull.getGenericComponentType()).thenReturn(null);
        Arguments a13 = Arguments.of(gaNull, RuntimeException.class);
        // 14. Wildcard with empty upper bounds (ArrayIndexOutOfBounds)
        WildcardType wcEmpty = Mockito.mock(WildcardType.class);
        Mockito.when(wcEmpty.getUpperBounds()).thenReturn(new Type[0]);
        Arguments a14 = Arguments.of(wcEmpty, ArrayIndexOutOfBoundsException.class);
        // 15. Wildcard with upper bounds [null] (ConfigException)
        WildcardType wcNullBound = Mockito.mock(WildcardType.class);
        Mockito.when(wcNullBound.getUpperBounds()).thenReturn(new Type[] { null });
        Arguments a15 = Arguments.of(wcNullBound, RuntimeException.class);
        return Stream.of(a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11, a12, a13, a14, a15);
    }

    @Test
    void rawTypeOf_Class_returnsSameClass() {
        // plain class
        assertEquals(String.class, ConfigMappingInterface.rawTypeOf(String.class));
        // primitive class
        assertEquals(int.class, ConfigMappingInterface.rawTypeOf(int.class));
        // non‑generic array class
        assertEquals(int[].class, ConfigMappingInterface.rawTypeOf(int[].class));
    }

    @Test
    void rawTypeOf_ParameterizedType_returnsRawClass() throws NoSuchFieldException {
        Field field = Dummy.class.getDeclaredField("list");
        // should be ParameterizedType List<String>
        Type genericType = field.getGenericType();
        assertTrue(genericType instanceof ParameterizedType);
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(genericType));
    }

    @Test
    void rawTypeOf_GenericArrayType_returnsArrayClass() throws NoSuchFieldException {
        Field field = Dummy.class.getDeclaredField("genericArray");
        // should be GenericArrayType List<String>[]
        Type genericType = field.getGenericType();
        assertTrue(genericType instanceof GenericArrayType);
        // Expected class is List[] (the runtime array class whose component type is List)
        Class<?> expected = Array.newInstance(List.class, 0).getClass();
        assertEquals(expected, ConfigMappingInterface.rawTypeOf(genericType));
    }

    @Test
    void rawTypeOf_WildcardType_upperBound() throws NoSuchFieldException {
        // Obtain the WildcardType from the field List<? extends Number>
        Field field = Dummy.class.getDeclaredField("wildcardExtends");
        ParameterizedType pt = (ParameterizedType) field.getGenericType();
        WildcardType wildcard = (WildcardType) pt.getActualTypeArguments()[0];
        assertTrue(wildcard instanceof WildcardType);
        // Upper bound of "? extends Number" is Number.class
        assertEquals(Number.class, ConfigMappingInterface.rawTypeOf(wildcard));
    }

    @Test
    void rawTypeOf_WildcardType_unbounded() throws NoSuchFieldException {
        // "? extends Object" is the implicit upper bound for an unbounded wildcard
        Field field = Dummy.class.getDeclaredField("wildcardUnbounded");
        ParameterizedType pt = (ParameterizedType) field.getGenericType();
        WildcardType wildcard = (WildcardType) pt.getActualTypeArguments()[0];
        assertEquals(Object.class, ConfigMappingInterface.rawTypeOf(wildcard));
    }

    @Test
    void rawTypeOf_UnsupportedType_throwsException() {
        // Create an anonymous Type that is not one of the supported kinds.
        Type unknown = new Type() {

            @Override
            public String toString() {
                return "UnknownType";
            }
        };
        // The implementation throws a ConfigMessages exception; we assert that *some* RuntimeException is raised.
        assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(unknown));
    }

    @Test
    void rawTypeOf_MapParameterizedType_returnsRawClass() throws NoSuchFieldException {
        Field field = DummyMapClass.class.getDeclaredField("map");
        // Map<String,Integer>
        Type genericType = field.getGenericType();
        assertTrue(genericType instanceof ParameterizedType);
        assertEquals(Map.class, ConfigMappingInterface.rawTypeOf(genericType));
    }

    @Test
    void rawTypeOf_GenericArrayWithWildcardComponent_returnsArrayOfUpperBound() throws NoSuchFieldException {
        Field field = DummyWildcardArrayClass.class.getDeclaredField("arr");
        // List<? extends CharSequence>[]
        Type genericType = field.getGenericType();
        assertTrue(genericType instanceof GenericArrayType);
        // Upper bound of the wildcard is CharSequence, so we expect CharSequence[]
        Class<?> expected = Array.newInstance(CharSequence.class, 0).getClass();
        assertEquals(expected, ConfigMappingInterface.rawTypeOf(genericType));
    }

    @Test
    void rawTypeOf_NullType_throwsException() {
        // The implementation ultimately delegates to ConfigMessages.msg.noRawType(null)
        // which throws a runtime exception (ConfigException). We assert a RuntimeException.
        assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(null));
    }

    @Test
    void rawTypeOf_ParameterizedTypeWithNullRawType_throwsException() {
        ParameterizedType mock = Mockito.mock(ParameterizedType.class);
        Mockito.when(mock.getRawType()).thenReturn(null);
        // rawTypeOf will recursively call itself with null -> exception
        assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(mock));
    }

    @Test
    void rawTypeOf_GenericArrayTypeWithNullComponent_throwsException() {
        GenericArrayType mock = Mockito.mock(GenericArrayType.class);
        Mockito.when(mock.getGenericComponentType()).thenReturn(null);
        // rawTypeOf will recurse with null -> exception
        assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(mock));
    }

    @Test
    void rawTypeOf_WildcardTypeWithEmptyUpperBounds_throwsArrayIndexOutOfBounds() {
        WildcardType mock = Mockito.mock(WildcardType.class);
        // empty array
        Mockito.when(mock.getUpperBounds()).thenReturn(new Type[0]);
        // The method accesses upperBounds[0] → AIOOBE
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.rawTypeOf(mock));
    }

    @Test
    void rawTypeOf_WildcardTypeWithNullUpperBound_throwsException() {
        WildcardType mock = Mockito.mock(WildcardType.class);
        Mockito.when(mock.getUpperBounds()).thenReturn(new Type[] { null });
        // rawTypeOf(null) → default branch → RuntimeException
        assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(mock));
    }

    @Test
    void rawTypeOf_WildcardTypeWithNullUpperBoundsArray_throwsException() {
        // Simulate a wildcard whose getUpperBounds() itself returns null
        WildcardType mock = Mockito.mock(WildcardType.class);
        Mockito.when(mock.getUpperBounds()).thenReturn(null);
        // The code checks for null and returns Object.class – but our implementation
        // returns Object.class only when upperBounds != null; if null it goes to else
        // branch and returns Object.class. To be safe we assert the result.
        assertEquals(Object.class, ConfigMappingInterface.rawTypeOf(mock));
    }

    @ParameterizedTest(name = "[{index}] rawTypeOf({0})")
    @MethodSource("provideJsonCases")
    void rawTypeOf_JsonCases(Type input, Object expected) {
        if (expected instanceof Class) {
            // happy path – expect a Class result
            assertEquals(expected, ConfigMappingInterface.rawTypeOf(input));
        } else if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(RuntimeException.class)) {
            // not used – kept for clarity
        } else if (expected instanceof RuntimeException) {
            // not reachable – placeholder
        } else if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(RuntimeException.class)) {
            // placeholder
        } else {
            // expected is an exception class
            Class<? extends Throwable> excClass = (Class<? extends Throwable>) expected;
            assertThrows(excClass, () -> ConfigMappingInterface.rawTypeOf(input));
        }
    }
}
