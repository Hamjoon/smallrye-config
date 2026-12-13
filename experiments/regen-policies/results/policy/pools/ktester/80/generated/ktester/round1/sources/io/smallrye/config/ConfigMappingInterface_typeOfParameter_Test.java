package io.smallrye.config;

import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;

class ConfigMappingInterface_typeOfParameter_Test {

    /**
     * Returns the {@code index}-th type argument of a parameterised {@link AnnotatedType}.
     *
     * @param type  the type to inspect; may be {@code null}
     * @param index the index of the type argument to obtain
     * @return the requested type argument, or the original {@code type} when it is not
     *         an {@link AnnotatedParameterizedType}
     * @throws ArrayIndexOutOfBoundsException if {@code type} is an
     *         {@code AnnotatedParameterizedType} and {@code index} is negative or
     *         greater than or equal to the number of actual type arguments
     */
    public static AnnotatedType typeOfParameter(AnnotatedType type, int index) {
        // 1. Null handling – the contract says we must return null.
        if (type == null) {
            return null;
        }
        // 2. If the type is a parameterised type we can safely cast.
        if (type instanceof AnnotatedParameterizedType) {
            AnnotatedParameterizedType paramType = (AnnotatedParameterizedType) type;
            AnnotatedType[] args = paramType.getAnnotatedActualTypeArguments();
            // 3. Validate the requested index.
            if (index < 0 || index >= args.length) {
                throw new ArrayIndexOutOfBoundsException("Invalid type argument index: " + index + " (available: " + args.length + ')');
            }
            // 4. Return the *exact* object from the underlying array – no copying!
            return args[index];
        }
        // 5. Non‑parameterised types – the index is ignored, return the original type.
        return type;
    }

    /**
     * Helper method that returns a parameterised type {@code Map<String,Integer>}.
     */
//     @SuppressWarnings("unused")
//     private static Map<String, Integer> parameterisedReturnType() {
//         return null;
//     }

    /**
     * Helper method that returns a non‑parameterised type {@code String}.
     */
    @SuppressWarnings("unused")
    private static String nonParameterisedReturnType() {
        return null;
    }

//     @Test
//     void typeOfParameter_returnsActualArgument_whenAnnotatedParameterizedType() throws NoSuchMethodException {
//         // Obtain the AnnotatedReturnType of a method that returns Map<String,Integer>
//         AnnotatedType annotatedReturn = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("parameterisedReturnType").getAnnotatedReturnType();
//         // Verify that the type is indeed an AnnotatedParameterizedType
//         assertTrue(annotatedReturn instanceof AnnotatedParameterizedType, "The return type should be an AnnotatedParameterizedType");
//         AnnotatedParameterizedType paramType = (AnnotatedParameterizedType) annotatedReturn;
//         // First type argument (String)
//         AnnotatedType firstArg = ConfigMappingInterface.typeOfParameter(paramType, 0);
//         assertSame(paramType.getAnnotatedActualTypeArguments()[0], firstArg, "First type argument should be returned");
//         // Second type argument (Integer)
//         AnnotatedType secondArg = ConfigMappingInterface.typeOfParameter(paramType, 1);
//         assertSame(paramType.getAnnotatedActualTypeArguments()[1], secondArg, "Second type argument should be returned");
//     }

//     @Test
//     void typeOfParameter_returnsOriginal_whenNotAnnotatedParameterizedType() throws NoSuchMethodException {
//         // Obtain the AnnotatedReturnType of a method that returns a plain String
//         AnnotatedType annotatedReturn = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("nonParameterisedReturnType").getAnnotatedReturnType();
//         // Ensure it is NOT an AnnotatedParameterizedType
//         assertFalse(annotatedReturn instanceof AnnotatedParameterizedType, "The return type should NOT be an AnnotatedParameterizedType");
//         // The method should simply return the supplied type unchanged (index is ignored)
//         AnnotatedType result = ConfigMappingInterface.typeOfParameter(annotatedReturn, 0);
//         assertSame(annotatedReturn, result, "When the type is not parameterised, the original AnnotatedType must be returned");
//     }

    // ----------------------------------------------------------------------
//     @SuppressWarnings("unused")
//     private static List<String> listStringReturn() {
//         return null;
//     }

//     @SuppressWarnings("unused")
//     private static Map<String, Integer> mapStringIntegerReturn() {
//         return null;
//     }

//     @SuppressWarnings("unused")
//     private static Set<Double> setDoubleReturn() {
//         return null;
//     }

//     @SuppressWarnings("unused")
//     private static List rawListReturn() {
//         // raw generic, no type arguments
//         return null;
//     }

//     @SuppressWarnings("unused")
//     private static Map<? extends Number, ? super Integer> wildcardMapReturn() {
//         return null;
//     }

//     @SuppressWarnings("unused")
//     private static List<List<String>> nestedListReturn() {
//         return null;
//     }

    @SuppressWarnings("unused")
    private static Boolean booleanReturn() {
        return null;
    }

//     @SuppressWarnings("unused")
//     private static ArrayList rawArrayListReturn() {
//         // raw type, no generics
//         return null;
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_validIndex_onListString() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("listStringReturn").getAnnotatedReturnType();
//         assertTrue(annotated instanceof AnnotatedParameterizedType, "Return type must be an AnnotatedParameterizedType");
//         AnnotatedParameterizedType param = (AnnotatedParameterizedType) annotated;
//         AnnotatedType firstArg = ConfigMappingInterface.typeOfParameter(param, 0);
//         assertSame(param.getAnnotatedActualTypeArguments()[0], firstArg, "First generic argument (String) should be returned");
//     }

//     @Test
//     void typeOfParameter_validIndex_onMapStringInteger() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("mapStringIntegerReturn").getAnnotatedReturnType();
//         assertTrue(annotated instanceof AnnotatedParameterizedType, "Return type must be an AnnotatedParameterizedType");
//         AnnotatedParameterizedType param = (AnnotatedParameterizedType) annotated;
//         AnnotatedType secondArg = ConfigMappingInterface.typeOfParameter(param, 1);
//         assertSame(param.getAnnotatedActualTypeArguments()[1], secondArg, "Second generic argument (Integer) should be returned");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_invalidIndex_throwsArrayIndexOutOfBounds() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("setDoubleReturn").getAnnotatedReturnType();
//         assertTrue(annotated instanceof AnnotatedParameterizedType, "Return type must be an AnnotatedParameterizedType");
//         AnnotatedParameterizedType param = (AnnotatedParameterizedType) annotated;
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(param, 2), "Index 2 is out of bounds for Set<Double> (only one argument)");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_negativeIndex_throwsArrayIndexOutOfBounds() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("listStringReturn").getAnnotatedReturnType();
//         AnnotatedParameterizedType param = (AnnotatedParameterizedType) annotated;
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(param, -1), "Negative index should cause ArrayIndexOutOfBoundsException");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_rawGeneric_throwsArrayIndexOutOfBounds() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("rawListReturn").getAnnotatedReturnType();
//         assertTrue(annotated instanceof AnnotatedParameterizedType, "Raw List is still an AnnotatedParameterizedType");
//         AnnotatedParameterizedType param = (AnnotatedParameterizedType) annotated;
//         assertEquals(0, param.getAnnotatedActualTypeArguments().length, "Raw generic should have zero actual type arguments");
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.typeOfParameter(param, 0), "Any index on a raw generic must throw ArrayIndexOutOfBoundsException");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_wildcardArguments_first() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("wildcardMapReturn").getAnnotatedReturnType();
//         AnnotatedParameterizedType param = (AnnotatedParameterizedType) annotated;
//         AnnotatedType first = ConfigMappingInterface.typeOfParameter(param, 0);
//         assertSame(param.getAnnotatedActualTypeArguments()[0], first, "First wildcard argument (? extends Number) must be returned");
//     }

//     @Test
//     void typeOfParameter_wildcardArguments_second() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("wildcardMapReturn").getAnnotatedReturnType();
//         AnnotatedParameterizedType param = (AnnotatedParameterizedType) annotated;
//         AnnotatedType second = ConfigMappingInterface.typeOfParameter(param, 1);
//         assertSame(param.getAnnotatedActualTypeArguments()[1], second, "Second wildcard argument (? super Integer) must be returned");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_nestedGenericArgument() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("nestedListReturn").getAnnotatedReturnType();
//         AnnotatedParameterizedType outer = (AnnotatedParameterizedType) annotated;
//         AnnotatedType inner = ConfigMappingInterface.typeOfParameter(outer, 0);
//         // The inner argument itself should be a parameterised type (List<String>)
//         assertTrue(inner instanceof AnnotatedParameterizedType, "Inner type argument should be an AnnotatedParameterizedType");
//         AnnotatedParameterizedType innerParam = (AnnotatedParameterizedType) inner;
//         assertEquals(String.class, innerParam.getAnnotatedActualTypeArguments()[0].getType(), "Inner List's type argument must be String");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_nonParameterized_returnsOriginal() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("booleanReturn").getAnnotatedReturnType();
//         assertFalse(annotated instanceof AnnotatedParameterizedType, "Boolean return type must NOT be an AnnotatedParameterizedType");
//         AnnotatedType result = ConfigMappingInterface.typeOfParameter(annotated, 0);
//         assertSame(annotated, result, "Original AnnotatedType should be returned for non‑parameterised type");
//     }

//     @Test
//     void typeOfParameter_nonParameterized_negativeIndex_returnsOriginal() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("booleanReturn").getAnnotatedReturnType();
//         AnnotatedType result = ConfigMappingInterface.typeOfParameter(annotated, -5);
//         assertSame(annotated, result, "Original AnnotatedType should be returned even for negative index");
//     }

//     @Test
//     void typeOfParameter_rawNonParameterized_returnsOriginal() throws NoSuchMethodException {
//         AnnotatedType annotated = ConfigMappingInterface_typeOfParameter_Test.class.getDeclaredMethod("rawArrayListReturn").getAnnotatedReturnType();
//         // rawArrayListReturn returns a raw class, not an AnnotatedParameterizedType
//         assertFalse(annotated instanceof AnnotatedParameterizedType, "Raw ArrayList return type must NOT be an AnnotatedParameterizedType");
//         AnnotatedType result = ConfigMappingInterface.typeOfParameter(annotated, 5);
//         assertSame(annotated, result, "Original AnnotatedType should be returned for raw non‑parameterised type");
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void typeOfParameter_nullInput_returnsNull() {
//         AnnotatedType result = ConfigMappingInterface.typeOfParameter(null, 0);
//         assertNull(result, "When the supplied AnnotatedType is null the method must return null");
//     }
}