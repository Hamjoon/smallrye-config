import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_forClassLoader_Test {

//     private SmallRyeConfigBuilder builder;

    @Mock
    private ClassLoader mockClassLoader;

    class SubClassLoader extends ClassLoader {

        SubClassLoader(ClassLoader parent) {
            super(parent);
        }
    }

//     class SubClassLoader extends ClassLoader {

        SubClassLoader(ClassLoader parent) {
            super(parent);
        }
    }

//     class SubClassLoader extends ClassLoader {

        SubClassLoader(ClassLoader parent) {
            super(parent);
        }
    }

    /**
     * Simple subclass used in some tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test.
//         builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        builder = null;
    }

    private static Stream<Arguments> provideForClassLoaderScenarios() {
        ClassLoader custom = new ClassLoader() {
        };
        ClassLoader first = new ClassLoader() {
        };
        ClassLoader second = new ClassLoader() {
        };
        // 1) non‑null custom ClassLoader
        // 2) null ClassLoader
        // 3) two successive calls with different ClassLoaders
        return Stream.of(Arguments.of("non‑null custom ClassLoader", new ClassLoader[] { custom }, custom), Arguments.of("null ClassLoader", new ClassLoader[] { null }, null), Arguments.of("two successive calls with different ClassLoaders", new ClassLoader[] { first, second }, second));
    }

//     @Test
//     void forClassLoaderShouldReturnSameBuilderInstance() {
//         SmallRyeConfigBuilder returned = builder.forClassLoader(mockClassLoader);
//         assertSame(builder, returned, "forClassLoader should return the same builder instance for fluent usage");
//     }

    @Test
    void forClassLoaderShouldStoreProvidedClassLoader() {
        builder.forClassLoader(mockClassLoader);
        ClassLoader actual = builder.getClassLoader();
        assertSame(mockClassLoader, actual, "The class loader set via forClassLoader must be returned by getClassLoader");
    }

    /**
     * Group: forClassLoader
     * Cases:
     *   1) non‑null custom ClassLoader
     *   2) null ClassLoader
     *   3) two successive calls with different ClassLoaders
     */
//     @ParameterizedTest(name = "{index} => description={0}")
//     @MethodSource("provideForClassLoaderScenarios")
//     void forClassLoaderVariousScenarios(String description, ClassLoader[] inputs, ClassLoader expectedFinal) {
//         // Apply each input sequentially, asserting that each call returns the same builder.
//         for (ClassLoader cl : inputs) {
//             SmallRyeConfigBuilder returned = builder.forClassLoader(cl);
//             assertSame(builder, returned, "Each call to forClassLoader must return the original builder (fluent API)");
//         }
//         // Verify the final stored ClassLoader matches expectation.
//         assertSame(expectedFinal, builder.getClassLoader(), "After the sequence of calls the stored ClassLoader should be the last supplied value");
//     }

    /**
     * Group: forClassLoader_sameInstanceRepeated
     * Verify that repeated calls with the *same* instance keep the reference unchanged.
     */
//     @Test
//     void forClassLoaderSameInstanceRepeated() {
//         ClassLoader custom = new ClassLoader() {
//         };
//         // first call
//         SmallRyeConfigBuilder r1 = builder.forClassLoader(custom);
//         assertSame(builder, r1, "First call must return the same builder instance");
//         // second call with the identical instance
//         SmallRyeConfigBuilder r2 = builder.forClassLoader(custom);
//         assertSame(builder, r2, "Second call must also return the same builder instance");
//         // final stored loader must be the exact same object (identity)
//         assertSame(custom, builder.getClassLoader(), "Stored ClassLoader must be the exact same reference as the supplied one");
//     }

    /**
     * Group: forClassLoader_customSubclass
     * Ensure a user‑defined subclass of {@link ClassLoader} is accepted unchanged.
     */
//     @Test
//     void forClassLoaderAcceptsCustomSubclass() {
//         class SubClassLoader extends ClassLoader {
// 
//             SubClassLoader(ClassLoader parent) {
//                 super(parent);
//             }
//         }
//         ClassLoader parent = Thread.currentThread().getContextClassLoader();
//         ClassLoader sub = new SubClassLoader(parent);
//         SmallRyeConfigBuilder returned = builder.forClassLoader(sub);
//         assertSame(builder, returned, "Method should return the same builder for fluent usage");
//         assertSame(sub, builder.getClassLoader(), "Builder must store the custom subclass instance unchanged");
//     }

    /**
     * Group: forClassLoader_nullThenNonNull
     * Verify that a later non‑null assignment overrides a previous null.
     */
    @Test
    void forClassLoaderNullThenNonNull() {
        ClassLoader nonNull = new ClassLoader() {
        };
        // first call with null
        builder.forClassLoader(null);
        assertNull(builder.getClassLoader(), "After setting null, getClassLoader should return null");
        // second call with non‑null
        builder.forClassLoader(nonNull);
        assertSame(nonNull, builder.getClassLoader(), "Non‑null ClassLoader set after null must replace the stored value");
    }

    /**
     * Group: forClassLoader_initialState
     * Passing the default context ClassLoader should leave the internal state unchanged.
     */
//     @Test
//     void forClassLoaderWithDefaultContextClassLoaderIsIdempotent() {
//         ClassLoader defaultCl = SecuritySupport.getContextClassLoader();
//         // capture initial state
//         ClassLoader before = builder.getClassLoader();
//         // invoke with the same default loader
//         builder.forClassLoader(defaultCl);
//         ClassLoader after = builder.getClassLoader();
//         assertSame(defaultCl, before, "Initial builder should already hold the context ClassLoader");
//         assertSame(after, defaultCl, "After invoking forClassLoader with the same default loader, the stored reference must stay identical");
//     }

    /**
     * Group: forClassLoader_chainingWithOtherMethods
     * Confirm that subsequent builder configuration does not disturb the stored ClassLoader.
     */
//     @Test
//     void forClassLoaderDoesNotAffectSubsequentBuilderCalls() {
//         // set a custom loader first
//         builder.forClassLoader(mockClassLoader);
//         // chain another configuration method
//         SmallRyeConfigBuilder afterChain = builder.addDefaultSources();
//         // both calls must return the same instance
//         assertSame(builder, afterChain, "addDefaultSources should return the same builder instance for fluent chaining");
//         // the previously set ClassLoader must still be present
//         assertSame(mockClassLoader, builder.getClassLoader(), "Stored ClassLoader must survive calls to other builder methods");
//     }
}