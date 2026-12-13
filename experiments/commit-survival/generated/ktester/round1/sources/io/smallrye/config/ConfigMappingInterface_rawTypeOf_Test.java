import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_rawTypeOf_Test {

    // ParameterizedType: List<String>
    @SuppressWarnings("unused")
    private List<String> listStringField;

    // GenericArrayType: List<String>[]
    @SuppressWarnings("unused")
    private List<String>[] genericArrayField;

    // WildcardType: ? extends Number
    @SuppressWarnings("unused")
    private List<? extends Number> wildcardExtendsField;

    // Wildcard upper bound is ParameterizedType
    @SuppressWarnings("unused")
    private List<? extends List<String>> wildcardListExtendsListField;

    // Two‑dimensional generic array
    @SuppressWarnings("unused")
    private List<String>[][] genericArray2DField;

    class UnrecognizedType implements Type {
    }

//     class UnrecognizedType implements Type {
    }

//     class UnrecognizedType implements Type {
    }

//     @Test
//     void rawTypeOf_whenClass_shouldReturnSameClass() {
//         assertEquals(String.class, ConfigMappingInterface.rawTypeOf(String.class));
//     }

//     @Test
//     void rawTypeOf_whenParameterizedType_shouldReturnRawClass() throws NoSuchFieldException {
//         // Obtain the ParameterizedType for List<String>
//         Field f = ConfigMappingInterface_rawTypeOf_Test.class.getDeclaredField("listStringField");
//         // this is a ParameterizedType
//         Type genericType = f.getGenericType();
//         assertTrue(genericType instanceof ParameterizedType, "Expected a ParameterizedType");
//         Class<?> result = ConfigMappingInterface.rawTypeOf(genericType);
//         assertEquals(List.class, result);
//     }

//     @Test
//     void rawTypeOf_whenGenericArrayType_shouldReturnArrayClassOfComponentRawType() throws NoSuchFieldException {
//         // Obtain the GenericArrayType for List<String>[]
//         Field f = ConfigMappingInterface_rawTypeOf_Test.class.getDeclaredField("genericArrayField");
//         // this is a GenericArrayType
//         Type genericType = f.getGenericType();
//         assertTrue(genericType instanceof GenericArrayType, "Expected a GenericArrayType");
//         Class<?> result = ConfigMappingInterface.rawTypeOf(genericType);
//         // The component type is List<String>, whose raw type is List, therefore we expect List[].class
//         assertTrue(result.isArray(), "Result should be an array class");
//         assertEquals(List.class, result.getComponentType());
//     }

//     @Test
//     void rawTypeOf_whenWildcardTypeWithUpperBound_shouldReturnUpperBoundRawType() throws NoSuchFieldException {
//         // Obtain the WildcardType for List<? extends Number>
//         Field f = ConfigMappingInterface_rawTypeOf_Test.class.getDeclaredField("wildcardExtendsField");
//         // this is a ParameterizedType
//         Type genericType = f.getGenericType();
//         assertTrue(genericType instanceof ParameterizedType, "Expected a ParameterizedType");
//         // Extract the actual type argument which is a WildcardType
//         Type[] typeArgs = ((ParameterizedType) (genericType)).getActualTypeArguments();
//         assertEquals(1, typeArgs.length);
//         Type wildcard = typeArgs[0];
//         assertTrue(wildcard instanceof WildcardType, "Expected a WildcardType");
//         Class<?> result = ConfigMappingInterface.rawTypeOf(wildcard);
//         assertEquals(Number.class, result);
//     }

//     @Test
//     void rawTypeOf_whenUnsupportedType_shouldThrowException() {
//         // Create a dummy Type implementation that is not handled by rawTypeOf
//         Type unsupported = new Type() {
// 
//             @Override
//             public String toString() {
//                 return "UnsupportedType";
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(unsupported));
//         // The message comes from ConfigMessages.msg.noRawType(type); we only verify that an exception is thrown.
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void rawTypeOf_whenWildcardUpperBoundIsParameterizedType_shouldResolveToRawClass() throws NoSuchFieldException {
//         // Field type: List<? extends List<String>>
//         Field f = ConfigMappingInterface_rawTypeOf_Test.class.getDeclaredField("wildcardListExtendsListField");
//         // ParameterizedType
//         Type genericType = f.getGenericType();
//         Type[] args = ((ParameterizedType) (genericType)).getActualTypeArguments();
//         // ? extends List<String>
//         WildcardType wildcard = ((WildcardType) (args[0]));
//         Class<?> result = ConfigMappingInterface.rawTypeOf(wildcard);
//         assertEquals(List.class, result);
//     }

//     @Test
//     void rawTypeOf_whenNull_shouldThrowException() {
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(null));
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void rawTypeOf_whenWildcardNullBounds_shouldFallBackToObject() {
//         WildcardType wt = new WildcardType() {
// 
//             @Override
//             public Type[] getUpperBounds() {
//                 return null;
//             }
// 
//             @Override
//             public Type[] getLowerBounds() {
//                 return new Type[0];
//             }
//         };
//         Class<?> result = ConfigMappingInterface.rawTypeOf(wt);
//         assertEquals(Object.class, result);
//     }

//     @Test
//     void rawTypeOf_whenWildcardEmptyUpperBounds_shouldThrowArrayIndexOutOfBounds() {
//         WildcardType wt = new WildcardType() {
// 
//             @Override
//             public Type[] getUpperBounds() {
//                 return new Type[0];
//             }
// 
//             @Override
//             public Type[] getLowerBounds() {
//                 return new Type[0];
//             }
//         };
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ConfigMappingInterface.rawTypeOf(wt));
//     }

//     @Test
//     void rawTypeOf_whenWildcardUpperBoundContainsNull_shouldThrowNoRawTypeException() {
//         WildcardType wt = new WildcardType() {
// 
//             @Override
//             public Type[] getUpperBounds() {
//                 return new Type[] { null };
//             }
// 
//             @Override
//             public Type[] getLowerBounds() {
//                 return new Type[0];
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(wt));
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void rawTypeOf_whenWildcardUpperBoundUnrecognizedType_shouldThrowNoRawTypeException() {
//         class UnrecognizedType implements Type {
//         }
//         WildcardType wt = new WildcardType() {
// 
//             @Override
//             public Type[] getUpperBounds() {
//                 return new Type[] { new UnrecognizedType() };
//             }
// 
//             @Override
//             public Type[] getLowerBounds() {
//                 return new Type[0];
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(wt));
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void rawTypeOf_whenParameterizedTypeReturnsNullRawType_shouldThrowNoRawTypeException() {
//         ParameterizedType pt = new ParameterizedType() {
// 
//             @Override
//             public Type[] getActualTypeArguments() {
//                 return new Type[0];
//             }
// 
//             @Override
//             public Type getRawType() {
//                 return null;
//             }
// 
//             @Override
//             public Type getOwnerType() {
//                 return null;
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(pt));
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void rawTypeOf_whenGenericArrayTypeComponentIsNull_shouldThrowNoRawTypeException() {
//         GenericArrayType gat = new GenericArrayType() {
// 
//             @Override
//             public Type getGenericComponentType() {
//                 return null;
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConfigMappingInterface.rawTypeOf(gat));
//         assertNotNull(thrown.getMessage());
//     }

//     @Test
//     void rawTypeOf_whenWildcardComponentInGenericArray_shouldResolveToArrayOfUpperBoundRawType() {
//         // Wildcard ? extends Number
//         WildcardType wildcard = new WildcardType() {
// 
//             @Override
//             public Type[] getUpperBounds() {
//                 return new Type[] { Number.class };
//             }
// 
//             @Override
//             public Type[] getLowerBounds() {
//                 return new Type[0];
//             }
//         };
//         // GenericArrayType whose component is the above wildcard
//         GenericArrayType gat = new GenericArrayType() {
// 
//             @Override
//             public Type getGenericComponentType() {
//                 return wildcard;
//             }
//         };
//         Class<?> result = ConfigMappingInterface.rawTypeOf(gat);
//         assertTrue(result.isArray(), "Result must be an array class");
//         assertEquals(Number.class, result.getComponentType());
//     }

//     @Test
//     void rawTypeOf_whenTwoDimensionalGenericArray_shouldReturnCorrectArrayClass() throws NoSuchFieldException {
//         // Field type: List<String>[][]
//         // First level GenericArrayType: component = List<String>
//         ParameterizedType listString = (ParameterizedType) ConfigMappingInterface_rawTypeOf_Test.class.getDeclaredField("listStringField").getGenericType();
//         GenericArrayType level1 = new GenericArrayType() {
// 
//             @Override
//             public Type getGenericComponentType() {
//                 return listString;
//             }
//         };
//         // Second level GenericArrayType: component = level1
//         GenericArrayType level2 = new GenericArrayType() {
// 
//             @Override
//             public Type getGenericComponentType() {
//                 return level1;
//             }
//         };
//         Class<?> result = ConfigMappingInterface.rawTypeOf(level2);
//         assertTrue(result.isArray(), "Result must be an array class");
//         assertTrue(result.getComponentType().isArray(), "Result must be a two‑dimensional array");
//         assertEquals(List.class, result.getComponentType().getComponentType());
//     }
}