package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.*;
import java.util.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Serializable;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_rawTypeOf_Test {

    /**
     * Simple interface to expose a {@link ParameterizedType}.
     */
    interface ParameterizedHolder {

        // return type is ParameterizedType
        Map<String, Integer> getMap();
    }

    /**
     * Simple interface to expose a {@link GenericArrayType}.
     */
    interface GenericArrayHolder {

        // return type is GenericArrayType
        List<String>[] getArray();
    }

    /**
     * Simple interface to expose a {@link WildcardType} as an upper bound.
     */
    interface WildcardHolder {

        // The generic return type is a ParameterizedType whose argument is a WildcardType.
        // We extract the WildcardType from the method's generic return type.
        List<? extends Number> getWildcardList();
    }

    /**
     * Interface used to obtain a {@link GenericArrayType} whose component is a TypeVariable.
     */
    interface GenericArrayWithVariableHolder {

        // return type is GenericArrayType with component TypeVariable
        <T> T[] getArray();
    }

    @Test
    void rawTypeOf_Class() {
        // Direct Class instance
        Class<?> result = ConfigMappingInterface.rawTypeOf(String.class);
        assertEquals(String.class, result);
    }

    @Test
    void rawTypeOf_ParameterizedType() throws NoSuchMethodException {
        // Obtain a ParameterizedType (Map<String,Integer>) via reflection
        Method method = ParameterizedHolder.class.getMethod("getMap");
        // ParameterizedType
        Type returnType = method.getGenericReturnType();
        assertTrue(returnType instanceof ParameterizedType, "Return type must be ParameterizedType");
        Class<?> result = ConfigMappingInterface.rawTypeOf(returnType);
        // The raw type of Map<String,Integer> is java.util.Map
        assertEquals(Map.class, result);
    }

    @Test
    void rawTypeOf_GenericArrayType() throws NoSuchMethodException {
        // Obtain a GenericArrayType (List<String>[]) via reflection
        Method method = GenericArrayHolder.class.getMethod("getArray");
        // GenericArrayType
        Type returnType = method.getGenericReturnType();
        assertTrue(returnType instanceof GenericArrayType, "Return type must be GenericArrayType");
        Class<?> result = ConfigMappingInterface.rawTypeOf(returnType);
        // Component raw type is List, so the array type should be List[].class
        assertEquals(List[].class, result);
    }

    @Test
    void rawTypeOf_WildcardType() throws NoSuchMethodException {
        // Extract the WildcardType from the method return type List<? extends Number>
        Method method = WildcardHolder.class.getMethod("getWildcardList");
        ParameterizedType pType = (ParameterizedType) method.getGenericReturnType();
        Type[] typeArgs = pType.getActualTypeArguments();
        assertEquals(1, typeArgs.length);
        assertTrue(typeArgs[0] instanceof WildcardType);
        WildcardType wildcard = (WildcardType) typeArgs[0];
        Class<?> result = ConfigMappingInterface.rawTypeOf(wildcard);
        // Upper bound of the wildcard is Number, so raw type should be Number.class
        assertEquals(Number.class, result);
    }

    @Test
    void rawTypeOf_WildcardWithNoUpperBounds() {
        // Construct a WildcardType that returns null for upper bounds
        WildcardType wildcard = new WildcardType() {

            @Override
            public Type[] getUpperBounds() {
                // simulate missing upper bounds
                return null;
            }

            @Override
            public Type[] getLowerBounds() {
                return new Type[0];
            }

            @Override
            public String getTypeName() {
                return "?";
            }
        };
        Class<?> result = ConfigMappingInterface.rawTypeOf(wildcard);
        // When upper bounds are null the implementation falls back to Object.class
        assertEquals(Object.class, result);
    }

    @Test
    void rawTypeOf_UnsupportedType_throwsException() {
        // Create a Type implementation that is not recognised by rawTypeOf
        Type unsupported = new Type() {

            @Override
            public String getTypeName() {
                return "Unsupported";
            }
        };
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(unsupported));
        // The message should contain the type name we supplied
        assertTrue(thrown.getMessage().contains("Unsupported"));
    }

    // -----------------------------------------------------------------
    @Test
    void rawTypeOf_Class_plain() {
        // Direct Class instance
        Class<?> result = ConfigMappingInterface.rawTypeOf(String.class);
        assertEquals(String.class, result);
    }

    @Test
    void rawTypeOf_Class_primitive() {
        // Primitive class should be returned unchanged
        Class<?> result = ConfigMappingInterface.rawTypeOf(int.class);
        assertEquals(int.class, result);
    }

    @Test
    void rawTypeOf_Class_array() {
        // Non‑generic array class is also treated as a plain Class
        Class<?> result = ConfigMappingInterface.rawTypeOf(String[].class);
        assertEquals(String[].class, result);
    }

    @Test
    void rawTypeOf_GenericArrayType_withComponentTypeVariable() throws NoSuchMethodException {
        // Obtain a GenericArrayType whose component type is a TypeVariable (T[])
        Method method = GenericArrayWithVariableHolder.class.getMethod("getArray");
        // GenericArrayType
        Type returnType = method.getGenericReturnType();
        assertTrue(returnType instanceof GenericArrayType, "Return type must be GenericArrayType");
        // The component type is a TypeVariable, which is unsupported → IllegalArgumentException
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.rawTypeOf(returnType));
        assertTrue(thrown.getMessage().contains("no raw type"));
    }

    // -----------------------------------------------------------------
    @Test
    void rawTypeOf_WildcardType_withUpperBound() throws NoSuchMethodException {
        // Extract the WildcardType from List<? extends Number>
        Method method = WildcardHolder.class.getMethod("getWildcardList");
        ParameterizedType pType = (ParameterizedType) method.getGenericReturnType();
        Type[] args = pType.getActualTypeArguments();
        assertEquals(1, args.length);
        assertTrue(args[0] instanceof WildcardType, "Argument must be WildcardType");
        WildcardType wildcard = (WildcardType) args[0];
        Class<?> result = ConfigMappingInterface.rawTypeOf(wildcard);
        // Upper bound is Number → raw type should be Number.class
        assertEquals(Number.class, result);
    }

    @Test
    void rawTypeOf_WildcardType_nullUpperBounds() {
        // WildcardType that returns null for upper bounds
        WildcardType wildcard = new WildcardType() {

            @Override
            public Type[] getUpperBounds() {
                return null;
            }

            @Override
            public Type[] getLowerBounds() {
                return new Type[0];
            }

            @Override
            public String getTypeName() {
                return "?";
            }
        };
        Class<?> result = ConfigMappingInterface.rawTypeOf(wildcard);
        // Implementation falls back to Object.class
        assertEquals(Object.class, result);
    }

    @Test
    void rawTypeOf_WildcardType_emptyUpperBounds() {
        // WildcardType with an empty upper‑bounds array – triggers ArrayIndexOutOfBoundsException
        WildcardType wildcard = new WildcardType() {

            @Override
            public Type[] getUpperBounds() {
                return new Type[0];
            }

            @Override
            public Type[] getLowerBounds() {
                return new Type[0];
            }

            @Override
            public String getTypeName() {
                return "?";
            }
        };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.rawTypeOf(wildcard));
    }

    @Test
    void rawTypeOf_WildcardType_multipleUpperBounds() {
        // Custom WildcardType with two upper bounds (Number and Serializable)
        WildcardType wildcard = new WildcardType() {

            @Override
            public Type[] getUpperBounds() {
                return new Type[] { Number.class, Serializable.class };
            }

            @Override
            public Type[] getLowerBounds() {
                return new Type[0];
            }

            @Override
            public String getTypeName() {
                return "? extends Number & Serializable";
            }
        };
        Class<?> result = ConfigMappingInterface.rawTypeOf(wildcard);
        // Only the first bound is considered → Number.class
        assertEquals(Number.class, result);
    }

    @Test
    void rawTypeOf_WildcardType_nullFirstUpperBound() {
        // Upper‑bounds array contains a null as the first element
        WildcardType wildcard = new WildcardType() {

            @Override
            public Type[] getUpperBounds() {
                return new Type[] { null };
            }

            @Override
            public Type[] getLowerBounds() {
                return new Type[0];
            }

            @Override
            public String getTypeName() {
                return "?";
            }
        };
        // The method recurses on the null element, which ends up in the fallback branch
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.rawTypeOf(wildcard));
        assertTrue(thrown.getMessage().contains("no raw type"));
    }

    @Test
    void rawTypeOf_NullArgument_throwsException() {
        // Passing null should trigger the fallback branch
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.rawTypeOf(null));
        assertTrue(thrown.getMessage().contains("null"));
    }
}