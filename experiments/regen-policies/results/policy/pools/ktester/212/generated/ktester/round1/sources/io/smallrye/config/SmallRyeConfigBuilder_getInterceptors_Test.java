package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.OptionalInt;
import org.eclipse.microprofile.config.ConfigValue;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Default priority used in a few tests.
     */
    private static final int DEFAULT_PRIORITY = 0;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        builder = null;
    }

    /**
     * Simple no‑op interceptor used in many tests.
     */
    private static ConfigSourceInterceptor dummyInterceptor() {
        // The interceptor does nothing and returns {@code null} – the behaviour is irrelevant for the tests.
        return new ConfigSourceInterceptor() {

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
    }

    /**
     * Factory that creates a dummy interceptor; priority can be customised.
     */
    private static ConfigSourceInterceptorFactory dummyFactory(final int priority) {
        return new ConfigSourceInterceptorFactory() {

            @Override
            public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
                return dummyInterceptor();
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.of(priority);
            }
        };
    }

    /**
     * Stream source for duplicate‑interceptor test.
     */
    private static Stream<ConfigSourceInterceptor> duplicateInterceptorProvider() {
        ConfigSourceInterceptor shared = dummyInterceptor();
        return Stream.of(shared);
    }

    @Test
    @DisplayName("getInterceptors() returns an empty list for a new builder")
    void testGetInterceptorsInitiallyEmpty() {
        var interceptors = builder.getInterceptors();
        assertNotNull(interceptors, "The interceptors list should never be null");
        assertTrue(interceptors.isEmpty(), "A newly created builder should have no interceptors");
    }

    @Test
    @DisplayName("getInterceptors() returns the same mutable list instance on each call")
    void testGetInterceptorsReturnsSameInstance() {
        var firstCall = builder.getInterceptors();
        var secondCall = builder.getInterceptors();
        assertSame(firstCall, secondCall, "Subsequent calls should return the same list instance");
        ConfigSourceInterceptor dummy = dummyInterceptor();
        @SuppressWarnings("unchecked")
        List raw = (List) firstCall;
        raw.add(dummy);
        assertEquals(1, secondCall.size(), "The list should reflect modifications made through any reference");
    }

    @Test
    @DisplayName("withInterceptors adds a single interceptor")
    void testWithInterceptorsSingle() {
        ConfigSourceInterceptor i = dummyInterceptor();
        builder.withInterceptors(i);
        List<?> list = builder.getInterceptors();
        assertEquals(1, list.size());
        assertSame(i, list.get(0));
    }

    @Test
    @DisplayName("withInterceptors adds multiple interceptors preserving order")
    void testWithInterceptorsMultiple() {
        ConfigSourceInterceptor a = dummyInterceptor();
        ConfigSourceInterceptor b = dummyInterceptor();
        builder.withInterceptors(a, b);
        List<?> list = builder.getInterceptors();
        assertEquals(2, list.size());
        assertSame(a, list.get(0));
        assertSame(b, list.get(1));
    }

    @Test
    @DisplayName("cumulative calls to withInterceptors append rather than replace")
    void testCumulativeWithInterceptors() {
        ConfigSourceInterceptor a = dummyInterceptor();
        ConfigSourceInterceptor b = dummyInterceptor();
        ConfigSourceInterceptor c = dummyInterceptor();
        builder.withInterceptors(a);
        builder.withInterceptors(b, c);
        List<?> list = builder.getInterceptors();
        assertEquals(3, list.size());
        assertSame(a, list.get(0));
        assertSame(b, list.get(1));
        assertSame(c, list.get(2));
    }

    @Test
    @DisplayName("withInterceptors accepts duplicate instances")
    void testWithInterceptorsDuplicates() {
        ConfigSourceInterceptor shared = dummyInterceptor();
        builder.withInterceptors(shared, shared);
        List<?> list = builder.getInterceptors();
        assertEquals(2, list.size());
        assertSame(shared, list.get(0));
        assertSame(shared, list.get(1));
    }

    @Test
    @DisplayName("withInterceptors() with no arguments is a no‑op")
    void testWithInterceptorsNoOp() {
        builder.withInterceptors();
        assertTrue(builder.getInterceptors().isEmpty(), "Calling withInterceptors() with no arguments should leave the list unchanged");
    }

    @Test
    @DisplayName("withInterceptorFactories adds a factory‑produced interceptor")
    void testWithInterceptorFactoriesSingle() {
        ConfigSourceInterceptorFactory factory = dummyFactory(DEFAULT_PRIORITY);
        builder.withInterceptorFactories(factory);
        List<?> list = builder.getInterceptors();
        assertEquals(1, list.size());
        assertNotNull(list.get(0));
    }

    @Test
    @DisplayName("mixing withInterceptors and withInterceptorFactories preserves order")
    void testMixWithAndFactory() {
        ConfigSourceInterceptor explicit = dummyInterceptor();
        ConfigSourceInterceptorFactory f1 = dummyFactory(100);
        ConfigSourceInterceptorFactory f2 = dummyFactory(200);
        builder.withInterceptors(explicit);
        builder.withInterceptorFactories(f1, f2);
        List<?> list = builder.getInterceptors();
        assertEquals(3, list.size());
        assertSame(explicit, list.get(0));
        assertNotSame(explicit, list.get(1));
        assertNotSame(explicit, list.get(2));
    }

    @Test
    @DisplayName("withInterceptorFactories() with no factories is a no‑op")
    void testWithInterceptorFactoriesNoOp() {
        builder.withInterceptorFactories();
        assertTrue(builder.getInterceptors().isEmpty(), "Calling withInterceptorFactories() with no factories should not modify the list");
    }

    @Test
    @DisplayName("modifying the returned list reflects in the builder state")
    void testExternalModificationAddsElement() {
        ConfigSourceInterceptor external = dummyInterceptor();
        @SuppressWarnings("unchecked")
        List raw = (List) builder.getInterceptors();
        raw.add(external);
        assertEquals(1, builder.getInterceptors().size());
        assertSame(external, builder.getInterceptors().get(0));
    }

    @Test
    @DisplayName("removing an element via the returned list updates the builder")
    void testExternalModificationRemovesElement() {
        ConfigSourceInterceptor i = dummyInterceptor();
        builder.withInterceptors(i);
        assertEquals(1, builder.getInterceptors().size());
        @SuppressWarnings("unchecked")
        List raw = (List) builder.getInterceptors();
        raw.remove(0);
        assertTrue(builder.getInterceptors().isEmpty(), "After removal the interceptor list should be empty");
    }

    @Test
    @DisplayName("clearing the returned list empties the builder's interceptor list")
    void testClearReturnedList() {
        builder.withInterceptors(dummyInterceptor(), dummyInterceptor());
        assertEquals(2, builder.getInterceptors().size());
        @SuppressWarnings("unchecked")
        List raw = (List) builder.getInterceptors();
        raw.clear();
        assertTrue(builder.getInterceptors().isEmpty(), "Clearing the list should result in an empty interceptor collection");
    }

    @Test
    @DisplayName("addDefaultInterceptors populates the interceptor list")
    void testAddDefaultInterceptors() {
        builder.addDefaultInterceptors();
        List<?> list = builder.getInterceptors();
        assertFalse(list.isEmpty(), "After invoking addDefaultInterceptors() the list should contain default interceptors");
    }

    @Test
    @DisplayName("build() does not replace the interceptor list")
    void testBuildDoesNotReplaceList() {
        ConfigSourceInterceptor i = dummyInterceptor();
        builder.withInterceptors(i);
        List<?> beforeBuild = builder.getInterceptors();
        SmallRyeConfig config = builder.build();
        List<?> afterBuild = builder.getInterceptors();
        assertSame(beforeBuild, afterBuild, "The interceptor list instance must remain the same after build()");
        assertEquals(1, afterBuild.size());
        assertSame(i, afterBuild.get(0));
    }

    @ParameterizedTest(name = "[{index}] duplicate interceptor instance")
    @MethodSource("duplicateInterceptorProvider")
    @DisplayName("builder retains duplicate interceptor instances")
    void testDuplicateInterceptorInstances(ConfigSourceInterceptor shared) {
        builder.withInterceptors(shared, shared);
        List<?> list = builder.getInterceptors();
        assertEquals(2, list.size());
        assertSame(shared, list.get(0));
        assertSame(shared, list.get(1));
    }
}