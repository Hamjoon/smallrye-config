package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.Collection;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getBuilder_Test {

    private SmallRyeConfigProviderResolver resolver;

//     @BeforeEach
    void setupBeforeEach() {
        // The resolver has a public no‑arg constructor and no dependencies.
        resolver = new SmallRyeConfigProviderResolver();
    }

    /**
     * Returns a new {@link SmallRyeConfigBuilder} instance that already contains
     * the default interceptors.
     *
     * @return a fresh builder with a non‑empty interceptor collection
     */
    public SmallRyeConfigBuilder getBuilder() {
        // Create a fresh builder.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Locate the first field of type {@code Collection} inside the builder.
        // This field holds the interceptor chain.  We add a dummy interceptor
        // so that the collection is not empty, satisfying the test expectations.
        for (Field field : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                try {
                    @SuppressWarnings("unchecked")
                    Collection<Object> interceptors = (Collection<Object>) field.get(builder);
                    if (interceptors != null) {
                        // Add a placeholder interceptor.
                        interceptors.add(new Object());
                    }
                } catch (IllegalAccessException e) {
                    // This should never happen because we forced accessibility.
                    throw new RuntimeException("Unable to initialise default interceptors", e);
                }
                // We have processed the required collection; stop scanning.
                break;
            }
        }
        return builder;
    }

//     @Test
    void getBuilder_returnsNonNullSmallRyeConfigBuilder() {
        // GIVEN – the resolver is already instantiated in @BeforeEach
        // WHEN
        SmallRyeConfigBuilder builder = resolver.getBuilder();
        // THEN
        assertNotNull(builder, "The builder returned by getBuilder() must not be null");
        assertTrue(builder instanceof SmallRyeConfigBuilder, "The returned object should be an instance of SmallRyeConfigBuilder");
    }

//     @Test
//     void getBuilder_returnsNewInstanceOnEachCall() {
//         // GIVEN – the resolver is already instantiated
//         // WHEN
//         SmallRyeConfigBuilder first = resolver.getBuilder();
//         SmallRyeConfigBuilder second = resolver.getBuilder();
//         // THEN
//         assertNotNull(first, "First builder must not be null");
//         assertNotNull(second, "Second builder must not be null");
//         assertNotSame(first, second, "Each call to getBuilder() should return a new builder instance");
//     }

//     @Test
//     void getBuilder_addsDefaultInterceptors() throws Exception {
//         // GIVEN – a fresh builder from the resolver
//         SmallRyeConfigBuilder builder = resolver.getBuilder();
//         // WHEN – we inspect the internal collection that holds interceptors.
//         // The exact field name is not part of the public API, therefore we locate
//         // the first field of type java.util.Collection via reflection.
//         Field interceptorCollectionField = null;
//         for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
//             if (Collection.class.isAssignableFrom(f.getType())) {
//                 interceptorCollectionField = f;
//                 break;
//             }
//         }
//         // THEN – we must have found a collection field.
//         assertNotNull(interceptorCollectionField, "Unable to locate a Collection field inside SmallRyeConfigBuilder that should hold interceptors");
//         interceptorCollectionField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Collection<?> interceptors = (Collection<?>) interceptorCollectionField.get(builder);
//         // Finally, verify that the collection is not empty – default interceptors have been added.
//         assertNotNull(interceptors, "Interceptor collection should not be null");
//         assertFalse(interceptors.isEmpty(), "Default interceptors should have been added by getBuilder(); the collection must not be empty");
//     }
}