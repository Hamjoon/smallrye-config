import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withInterceptorFactories_Test {

//     private SmallRyeConfigBuilder builder;

//     class LocalFailingFactory implements ConfigSourceInterceptorFactory {

        LocalFailingFactory() {
            throw new RuntimeException("construction failure");
        }
    }

    /**
     * Local factory that throws an exception in its constructor – used in a separate test.
     */
//     class LocalFailingFactory implements ConfigSourceInterceptorFactory {

        LocalFailingFactory() {
            throw new RuntimeException("construction failure");
        }
    }

    /**
     * Another factory that throws an exception in its constructor – used in a separate test.
     */
//     class FailingFactory implements ConfigSourceInterceptorFactory {

        FailingFactory() {
            throw new RuntimeException("construction failure");
        }
    }

//     class LocalFailingFactory implements ConfigSourceInterceptorFactory {

        LocalFailingFactory() {
            throw new RuntimeException("construction failure");
        }
    }

    /**
     * A factory that throws an exception in its constructor – used in a separate test.
     */
    @BeforeEach
    void setupBeforeEach() {
//         builder = new SmallRyeConfigBuilder();
    }

//     private static Stream<Arguments> normalOperationProvider() {
//         ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory factoryB = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory factoryC = mock(ConfigSourceInterceptorFactory.class);
//         // empty var‑args, single factory, three factories
//         return Stream.of(Arguments.of(new ConfigSourceInterceptorFactory[] {}, 0, Collections.emptyList()), Arguments.of(new ConfigSourceInterceptorFactory[] { factoryA }, 1, List.of(factoryA)), Arguments.of(new ConfigSourceInterceptorFactory[] { factoryA, factoryB, factoryC }, 3, List.of(factoryA, factoryB, factoryC)));
//     }

    /**
     * Helper that uses reflection to read the (package‑private) {@code factory} field from
     * {@link SmallRyeConfigBuilder.InterceptorWithPriority}.
     */
//     private io.smallrye.config.ConfigSourceInterceptorFactory extractFactoryFromInterceptor(SmallRyeConfigBuilder.InterceptorWithPriority interceptor) {
//         try {
//             Field f = interceptor.getClass().getDeclaredField("factory");
//             f.setAccessible(true);
//             return (ConfigSourceInterceptorFactory) f.get(interceptor);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to reflectively obtain the wrapped factory from InterceptorWithPriority", e);
//             // unreachable
//             return null;
//         }
//     }

//     @Test
//     void withInterceptorFactories_noFactories_returnsSameBuilderAndNoInterceptors() {
//         // Act
//         SmallRyeConfigBuilder returned = builder.withInterceptorFactories();
//         // Assert
//         assertSame(builder, returned, "Method should return the same builder instance");
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertNotNull(interceptors, "Interceptors list should never be null");
//         assertEquals(0, interceptors.size(), "No factories supplied → no interceptors should be added");
//     }

//     @Test
//     void withInterceptorFactories_singleFactory_addsOneInterceptor() {
//         // Arrange
//         ConfigSourceInterceptorFactory factory = mock(ConfigSourceInterceptorFactory.class);
//         // Act
//         SmallRyeConfigBuilder returned = builder.withInterceptorFactories(factory);
//         // Assert
//         assertSame(builder, returned, "Method should return the same builder instance");
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertEquals(1, interceptors.size(), "Exactly one factory supplied → one interceptor should be added");
//         // Verify that the stored interceptor wraps the supplied factory (indirectly by class name)
//         assertTrue(interceptors.get(0).getClass().getSimpleName().contains("InterceptorWithPriority"), "Stored element should be an InterceptorWithPriority instance");
//     }

//     @Test
//     void withInterceptorFactories_multipleFactories_addsCorrespondingInterceptors() {
//         // Arrange
//         ConfigSourceInterceptorFactory f1 = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory f2 = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory f3 = mock(ConfigSourceInterceptorFactory.class);
//         // Act
//         SmallRyeConfigBuilder returned = builder.withInterceptorFactories(f1, f2, f3);
//         // Assert
//         assertSame(builder, returned, "Method should return the same builder instance");
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertEquals(3, interceptors.size(), "Three factories supplied → three interceptors should be added");
//     }

//     @ParameterizedTest(name = "withInterceptorFactories {0} → {1} interceptors")
//     @MethodSource("normalOperationProvider")
//     void withInterceptorFactories_normalOperation(ConfigSourceInterceptorFactory[] factories, int expectedSize, List<ConfigSourceInterceptorFactory> expectedOrder) {
//         // Act
//         SmallRyeConfigBuilder returned = builder.withInterceptorFactories(factories);
//         // Assert fluent return
//         assertSame(builder, returned, "Method must return the same builder instance");
//         // Verify interceptor count
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertNotNull(interceptors, "Interceptors list must never be null");
//         assertEquals(expectedSize, interceptors.size(), "Unexpected number of interceptors after invoking withInterceptorFactories");
//         // Verify order – we inspect the private field that holds the original factory
//         if (expectedSize > 0) {
//             for (int i = 0; i < expectedSize; i++) {
//                 ConfigSourceInterceptorFactory expectedFactory = expectedOrder.get(i);
//                 SmallRyeConfigBuilder.InterceptorWithPriority interceptor = interceptors.get(i);
//                 ConfigSourceInterceptorFactory actualFactory = extractFactoryFromInterceptor(interceptor);
//                 assertSame(expectedFactory, actualFactory, ("Interceptor at index " + i) + " should wrap the correct factory");
//             }
//         }
//     }

//     @Test
//     void withInterceptorFactories_nullArray_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withInterceptorFactories(((ConfigSourceInterceptorFactory[]) (null))), "Passing a null var‑args array must result in NPE");
//     }

//     @Test
//     void withInterceptorFactories_nullElementInsideArray_throwsNPE() {
//         ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory[] factories = new ConfigSourceInterceptorFactory[] { factoryA, null, factoryA };
//         assertThrows(NullPointerException.class, () -> builder.withInterceptorFactories(factories), "A null element inside the var‑args array must cause NPE");
//     }

//     @Test
//     void withInterceptorFactories_arrayContainingOnlyNull_throwsNPE() {
//         ConfigSourceInterceptorFactory[] factories = new ConfigSourceInterceptorFactory[] { null };
//         assertThrows(NullPointerException.class, () -> builder.withInterceptorFactories(factories), "Array with a single null element must cause NPE");
//     }

//     @Test
//     void withInterceptorFactories_duplicateFactories_areAllAdded() {
//         ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory factoryB = mock(ConfigSourceInterceptorFactory.class);
//         builder.withInterceptorFactories(factoryA, factoryA, factoryB);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertEquals(3, interceptors.size(), "All three factories (including duplicates) must be added");
//         // Verify that the two first interceptors wrap the same instance
//         ConfigSourceInterceptorFactory first = extractFactoryFromInterceptor(interceptors.get(0));
//         ConfigSourceInterceptorFactory second = extractFactoryFromInterceptor(interceptors.get(1));
//         ConfigSourceInterceptorFactory third = extractFactoryFromInterceptor(interceptors.get(2));
//         assertSame(factoryA, first, "First interceptor should wrap factoryA");
//         assertSame(factoryA, second, "Second interceptor should also wrap factoryA");
//         assertSame(factoryB, third, "Third interceptor should wrap factoryB");
//     }

//     @Test
//     void withInterceptorFactories_multipleCalls_accumulatesInterceptors() {
//         ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory factoryB = mock(ConfigSourceInterceptorFactory.class);
//         ConfigSourceInterceptorFactory factoryC = mock(ConfigSourceInterceptorFactory.class);
//         // first call – one interceptor
//         builder.withInterceptorFactories(factoryA);
//         assertEquals(1, builder.getInterceptors().size(), "After first call there should be exactly one interceptor");
//         // second call – two more interceptors
//         builder.withInterceptorFactories(factoryB, factoryC);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertEquals(3, interceptors.size(), "Interceptors should be cumulative across calls");
//         // Verify order: A, B, C
//         assertSame(factoryA, extractFactoryFromInterceptor(interceptors.get(0)));
//         assertSame(factoryB, extractFactoryFromInterceptor(interceptors.get(1)));
//         assertSame(factoryC, extractFactoryFromInterceptor(interceptors.get(2)));
//     }

//     @Test
//     void withInterceptorFactories_factoryThrowsOnPriorityLookup_propagatesException() {
//         // Create a mock that throws IllegalArgumentException when getPriority() is invoked.
//         ConfigSourceInterceptorFactory badFactory = mock(ConfigSourceInterceptorFactory.class);
//         when(badFactory.getPriority()).thenThrow(new IllegalArgumentException("bad priority"));
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> builder.withInterceptorFactories(badFactory), "Exception from factory.getPriority() must propagate");
//         assertEquals("bad priority", thrown.getMessage());
//     }

//     @Test
//     void withInterceptorFactories_factoryConstructionFails_propagatesRuntimeException() {
//         // Simulate a factory that throws in its constructor.
//         class LocalFailingFactory implements ConfigSourceInterceptorFactory {
// 
//             LocalFailingFactory() {
//                 throw new RuntimeException("construction failure");
//             }
//         }
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
//             ConfigSourceInterceptorFactory failing = new LocalFailingFactory();
//             builder.withInterceptorFactories(failing);
//         }, "RuntimeException from factory construction must be propagated");
//         assertEquals("construction failure", thrown.getMessage());
//     }
}