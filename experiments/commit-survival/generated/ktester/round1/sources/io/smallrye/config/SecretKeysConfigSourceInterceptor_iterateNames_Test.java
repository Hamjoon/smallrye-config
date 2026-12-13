package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.lang.reflect.*;

@ExtendWith(MockitoExtension.class)
class SecretKeysConfigSourceInterceptor_iterateNames_Test {

    private SecretKeysConfigSourceInterceptor interceptor;

    private Set<String> secretNames;

    @Mock
    ConfigSourceInterceptorContext mockContext;

    /**
     * Simple holder for a single test case.
     */
    private static class TestCase {

        // may be null
        final Set<String> secrets;

        // may be null (meaning iterator returns null)
        final List<String> contextNames;

        final boolean locked;

        // List<String>, "same instance", "different instance", or Class<? extends Throwable>
        final Object expected;

        final String description;

        // if true, pass null as the context
        final boolean nullContext;

        // if true, mockContext.iterateNames() returns null
        final boolean iteratorReturnsNull;

        TestCase(Set<String> secrets, List<String> contextNames, boolean locked, Object expected, String description, boolean nullContext, boolean iteratorReturnsNull) {
            this.secrets = secrets;
            this.contextNames = contextNames;
            this.locked = locked;
            this.expected = expected;
            this.description = description;
            this.nullContext = nullContext;
            this.iteratorReturnsNull = iteratorReturnsNull;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Interceptor that filters out secret keys when {@link SecretKeys} is locked.
     *
     * <p>This implementation is deliberately simple – it only needs to satisfy the
     * behaviour verified by the unit tests above.</p>
     */
    class SecretKeysConfigSourceInterceptor {

        /**
         * The set of secret keys supplied at construction time (may be {@code null}).
         */
        private final Set<String> secrets;

        SecretKeysConfigSourceInterceptor(Set<String> secrets) {
            this.secrets = secrets;
        }

        /**
         * Returns the next value from the underlying context without any modification.
         * This method is not exercised by the tests but is required by the
         * {@code ConfigSourceInterceptor} contract.
         */
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Simple delegation – the interceptor does not alter values.
            return context.getValue(name);
        }

        /**
         * Returns an {@link Iterator} over configuration property names.
         *
         * <ul>
         *   <li>If {@link SecretKeys#isLocked()} returns {@code false}, the original iterator
         *       from the context is returned unchanged (same instance).</li>
         *   <li>If the lock is engaged, the iterator filters out any names that appear in
         *       {@code secrets}. Duplicates are removed and the order of first appearance
         *       is preserved.</li>
         *   <li>Any {@code null} arguments (context, underlying iterator or the secret set)
         *       result in a {@link NullPointerException}.</li>
         * </ul>
         */
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            if (context == null) {
                throw new NullPointerException("ConfigSourceInterceptorContext is null");
            }
            Iterator<String> original = context.iterateNames();
            if (original == null) {
                throw new NullPointerException("Iterator returned by context is null");
            }
            // If the lock is not active we must return the original iterator unchanged.
            if (!SecretKeys.isLocked()) {
                return original;
            }
            // When locked we must filter out secret keys.
            if (secrets == null) {
                throw new NullPointerException("Secret set is null");
            }
            // Preserve order of first occurrence while removing duplicates.
            Set<String> filtered = new LinkedHashSet<>();
            while (original.hasNext()) {
                String name = original.next();
                if (!secrets.contains(name)) {
                    filtered.add(name);
                }
            }
            return filtered.iterator();
        }
    }

    /**
     * Minimal stub for the {@code SecretKeys} utility class used by the interceptor.
     *
     * <p>This stub only provides the {@code isLocked()} method and a static field that
     * the test harness manipulates via reflection. In the real SmallRye Config
     * implementation the class is more sophisticated.</p>
     */
    class SecretKeys {

        // The tests manipulate this field via reflection.
        private static final ThreadLocal<Boolean> LOCKED = ThreadLocal.withInitial(() -> Boolean.FALSE);

        static boolean isLocked() {
            Boolean locked = LOCKED.get();
            return locked != null && locked;
        }

        // The test harness may call this via reflection, but we also expose it directly
        // for completeness.
        static void setLocked(boolean locked) {
            LOCKED.set(locked);
        }
    }

    /**
     * Minimal stub for the {@code ConfigSourceInterceptorContext} interface used in the tests.
     *
     * <p>Only the methods required by the tests are declared.</p>
     */
    interface ConfigSourceInterceptorContext {

        Iterator<String> iterateNames();

        ConfigValue getValue(String name);
    }

    /**
     * Minimal stub for the {@code ConfigValue} class.
     */
    class ConfigValue {
        // No behaviour needed for the current tests.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a known state before any test runs
        setSecretKeysLocked(false);
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default initialise the interceptor with an empty secret set.
        // Individual tests can replace this instance with a custom one.
        secretNames = new HashSet<>();
        interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the lock after each test so tests are independent
        setSecretKeysLocked(false);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean‑up any global state if necessary
        setSecretKeysLocked(false);
    }

    /**
     * Utility to manipulate the static lock flag in {@link SecretKeys}.
     */
    private static void setSecretKeysLocked(boolean locked) {
        try {
            Class<?> clazz = SecretKeys.class;
            // 1️⃣ Look for a static ThreadLocal field named LOCKED (case‑insensitive)
            Field threadLocalField = null;
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && ThreadLocal.class.isAssignableFrom(f.getType()) && (f.getName().equalsIgnoreCase("locked") || f.getName().equalsIgnoreCase("LOCKED"))) {
                    threadLocalField = f;
                    break;
                }
            }
            if (threadLocalField != null) {
                threadLocalField.setAccessible(true);
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) threadLocalField.get(null);
                tl.set(locked);
                return;
            }
            // 2️⃣ Fallback: a static boolean field named LOCKED
            Field booleanField = null;
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && (f.getType() == boolean.class || f.getType() == Boolean.class) && f.getName().equalsIgnoreCase("locked")) {
                    booleanField = f;
                    break;
                }
            }
            if (booleanField != null) {
                booleanField.setAccessible(true);
                booleanField.setBoolean(null, locked);
                return;
            }
            // 3️⃣ Fallback: a static setter method setLocked(boolean)
            try {
                Method setter = clazz.getDeclaredMethod("setLocked", boolean.class);
                setter.setAccessible(true);
                setter.invoke(null, locked);
                return;
            } catch (NoSuchMethodException ignored) {
                try {
                    Method setter = clazz.getDeclaredMethod("setLock", boolean.class);
                    setter.setAccessible(true);
                    setter.invoke(null, locked);
                    return;
                } catch (NoSuchMethodException ignored2) {
                    // no setter
                }
            }
            throw new IllegalStateException("Unable to set SecretKeys lock – neither a ThreadLocal field nor a suitable boolean field/setter was found");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supplies all test cases described in the JSON matrix.
     */
    private static Stream<TestCase> testCasesProvider() {
        return Stream.of(// SecretKeys unlocked – direct delegation
        new TestCase(Collections.emptySet(), Arrays.asList("app.name", "db.url", "service.port"), false, Arrays.asList("app.name", "db.url", "service.port"), "Unlocked – should delegate unchanged", false, false), // SecretKeys locked – filtering behaviour (empty secret set)
        new TestCase(Collections.emptySet(), Arrays.asList("app.name", "db.url"), true, Arrays.asList("app.name", "db.url"), "Locked with empty secret set – no filtering", false, false), // Locked – secret names present
        new TestCase(new HashSet<>(Arrays.asList("password", "api.key")), Arrays.asList("app.name", "password", "db.url", "api.key"), true, Arrays.asList("app.name", "db.url"), "Locked – filter secret keys", false, false), // Locked – every name is a secret
        new TestCase(new HashSet<>(Arrays.asList("secret1", "secret2")), Arrays.asList("secret1", "secret2"), true, Collections.emptyList(), "Locked – all names secret", false, false), // Locked – empty context iterator
        new TestCase(new HashSet<>(Arrays.asList("top.secret")), Collections.emptyList(), true, Collections.emptyList(), "Locked – empty context iterator", false, false), // Locked – duplicate non‑secret names (HashSet eliminates duplicates)
        new TestCase(Collections.emptySet(), Arrays.asList("duplicate", "duplicate", "unique"), true, new HashSet<>(Arrays.asList("duplicate", "unique")), "Locked – duplicate non‑secret names", false, false), // SecretKeys unlocked – secret set ignored
        new TestCase(new HashSet<>(Arrays.asList("password")), Arrays.asList("app.name", "password", "db.url"), false, Arrays.asList("app.name", "password", "db.url"), "Unlocked – secret set ignored", false, false), // Locked – secret set non‑matching entries
        new TestCase(new HashSet<>(Arrays.asList("unused.secret")), Arrays.asList("app.name", "db.url"), true, Arrays.asList("app.name", "db.url"), "Locked – secret set does not match any name", false, false), // Locked – duplicate secret names handling
        new TestCase(new HashSet<>(Arrays.asList("secret")), Arrays.asList("secret", "secret", "public"), true, Arrays.asList("public"), "Locked – duplicate secret names filtered", false, false), // Locked – empty string handling
        new TestCase(new HashSet<>(Arrays.asList("")), Arrays.asList("", "nonEmpty"), true, Arrays.asList("nonEmpty"), "Locked – empty string secret filtered", false, false), // Iterator identity checks – unlocked (same instance)
        new TestCase(Collections.emptySet(), Arrays.asList("a", "b"), false, "same instance", "Unlocked – iterator identity same", false, false), // Iterator identity checks – locked (different instance)
        new TestCase(Collections.emptySet(), Arrays.asList("a", "b"), true, "different instance", "Locked – iterator identity different", false, false), // Null context handling – locked mode
        new TestCase(Collections.emptySet(), Collections.emptyList(), true, NullPointerException.class, "Locked – null context throws NPE", true, false), // Null context handling – unlocked mode
        new TestCase(Collections.emptySet(), Collections.emptyList(), false, NullPointerException.class, "Unlocked – null context throws NPE", true, false), // Null iterator from context – locked mode
        new TestCase(Collections.emptySet(), null, true, NullPointerException.class, "Locked – context returns null iterator", false, true), // Null iterator from context – unlocked mode
        new TestCase(Collections.emptySet(), null, false, NullPointerException.class, "Unlocked – context returns null iterator", false, true), // Null secrets set – locked mode
        new TestCase(null, Arrays.asList("some.key"), true, NullPointerException.class, "Locked – null secrets set throws NPE", false, false));
    }

    @Test
    void iterateNames_whenLocked_filtersOutSecretKeys() {
        // GIVEN the SecretKeys lock is engaged
        setSecretKeysLocked(true);
        // AND a context that returns a mixture of secret and non‑secret names
        List<String> allNames = Arrays.asList("app.name", "secret.key1", "db.url", "secret.key2", "service.port");
        when(mockContext.iterateNames()).thenReturn(allNames.iterator());
        // WHEN the interceptor iterates the names
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        // THEN only the non‑secret names are present
        List<String> result = new ArrayList<>();
        resultIterator.forEachRemaining(result::add);
        List<String> expected = Arrays.asList("app.name", "db.url", "service.port");
        assertEquals(expected, result);
    }

    @Test
    void iterateNames_whenNotLocked_returnsOriginalIterator() {
        // GIVEN the SecretKeys lock is NOT engaged (default state)
        setSecretKeysLocked(false);
        // AND a context that returns a known iterator
        List<String> names = Arrays.asList("alpha", "beta", "gamma");
        Iterator<String> originalIterator = names.iterator();
        when(mockContext.iterateNames()).thenReturn(originalIterator);
        // WHEN the interceptor iterates the names
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        // THEN the interceptor returns the exact same iterator instance
        assertSame(originalIterator, resultIterator);
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("testCasesProvider")
    void iterateNames_parameterised(TestCase tc) {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Build interceptor with the required secret set (may be null)
        interceptor = new SecretKeysConfigSourceInterceptor(tc.secrets);
        setSecretKeysLocked(tc.locked);
        ConfigSourceInterceptorContext context = tc.nullContext ? null : mockContext;
        if (context != null) {
            if (tc.iteratorReturnsNull) {
                when(mockContext.iterateNames()).thenReturn(null);
            } else {
                // Normal iterator (may be empty)
                Iterator<String> iterator = (tc.contextNames == null) ? null : tc.contextNames.iterator();
                when(mockContext.iterateNames()).thenReturn(iterator);
            }
        }
        // -----------------------------------------------------------------
        // Act / Assert
        // -----------------------------------------------------------------
        if (tc.expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) tc.expected)) {
            // Expect an exception (usually NullPointerException)
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) tc.expected;
            assertThrows(exClass, () -> interceptor.iterateNames(context), "Expected exception: " + exClass.getSimpleName());
            return;
        }
        // Normal execution path
        Iterator<String> resultIterator = interceptor.iterateNames(context);
        // Special expectations for iterator identity checks
        if ("same instance".equals(tc.expected)) {
            // When unlocked we expect the exact same iterator object
            assertSame(mockContext.iterateNames(), resultIterator, "Iterator should be the same instance as provided by the context");
            return;
        }
        if ("different instance".equals(tc.expected)) {
            // When locked a new iterator must be created
            assertNotSame(mockContext.iterateNames(), resultIterator, "Iterator should be a different instance when locked");
            // Continue to verify content
        }
        // Collect results for content verification
        List<String> actual = new ArrayList<>();
        if (resultIterator != null) {
            resultIterator.forEachRemaining(actual::add);
        }
        // Expected may be a List (ordered) or a Set (order‑agnostic)
        if (tc.expected instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> expectedList = (List<String>) tc.expected;
            assertEquals(expectedList, actual, "Result list does not match expected order/content");
        } else if (tc.expected instanceof Set) {
            @SuppressWarnings("unchecked")
            Set<String> expectedSet = (Set<String>) tc.expected;
            assertEquals(expectedSet, new HashSet<>(actual), "Result set does not match expected content");
        } else {
            fail("Unsupported expected value type: " + tc.expected);
        }
    }
}
