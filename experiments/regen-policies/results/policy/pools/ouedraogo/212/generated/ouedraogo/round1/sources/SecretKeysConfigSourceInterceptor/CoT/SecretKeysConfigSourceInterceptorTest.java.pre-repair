package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigMessages;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link SecretKeysConfigSourceInterceptor}.
 *
 * <p>All tests are written using JUnit 4 and rely only on the public API
 * described in the problem statement.  No external mocking frameworks are
 * used for the SmallRye Config interfaces – a simple concrete implementation
 * of {@link ConfigSourceInterceptorContext} is provided inside the test class.</p>
 */
public class SecretKeysConfigSourceInterceptorTest {

    /** Simple stub implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> names;

        SimpleContext(Map<String, ConfigValue> values, List<String> names) {
            this.values = new HashMap<>(values);
            this.names = new ArrayList<>(names);
        }

        @Override
        public ConfigValue proceed(String name) {
            ConfigValue cv = values.get(name);
            if (cv == null) {
                // Return a minimal ConfigValue if the name is unknown – this mirrors the
                // behaviour of a real ConfigSource that would return null; the interceptor
                // simply forwards whatever it gets.
                return ConfigValue.builder().withName(name).withValue(null).build();
            }
            return cv;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the interceptor – delegate to proceed for completeness.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /**
     * Helper to (try to) set the internal lock flag of {@code SecretKeys}.
     * The real {@code SecretKeys} class is not part of the supplied source,
     * but the library keeps a private static boolean that controls {@code isLocked()}.
     * This method uses reflection to flip that flag for the purpose of testing.
     */
    private void setSecretKeysLocked(boolean locked) throws Exception {
        Class<?> clazz = Class.forName("io.smallrye.config.SecretKeys");
        // Most implementations use a field called "locked" – try that first.
        try {
            Field f = clazz.getDeclaredField("locked");
            f.setAccessible(true);
            f.setBoolean(null, locked);
            return;
        } catch (NoSuchFieldException ignored) {
            // Some versions use "isLocked" or similar; try a generic approach.
        }
        // Fallback: look for any static boolean field and set it.
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getType() == boolean.class && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                f.setBoolean(null, locked);
                return;
            }
        }
        // If we cannot find a suitable field, the tests that need a locked state will be
        // skipped at runtime.
        throw new IllegalStateException("Unable to set SecretKeys lock state via reflection");
    }

    /** Builds a {@link ConfigValue} with the given name and a deterministic value. */
    private ConfigValue buildConfigValue(String name) {
        return ConfigValue.builder()
                .withName(name)
                .withValue("value-for-" + name)
                .build();
    }

    // -------------------------------------------------------------------------
    //  Public method signatures extracted from SecretKeysConfigSourceInterceptor
    // -------------------------------------------------------------------------
    // ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    // Iterator<String> iterateNames(ConfigSourceInterceptorContext context)

    // -------------------------------------------------------------------------
    //  Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetValue_NotLocked_NotSecret() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("mySecret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(false);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("regularKey", buildConfigValue("regularKey"));
        SimpleContext ctx = new SimpleContext(store, Collections.emptyList());

        // Act
        ConfigValue result = interceptor.getValue(ctx, "regularKey");

        // Assert
        assertNotNull(result);
        assertEquals("regularKey", result.getName());
        assertEquals("value-for-regularKey", result.getValue());
    }

    @Test
    public void testGetValue_NotLocked_SecretKeyAllowed() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("mySecret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(false);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("mySecret", buildConfigValue("mySecret"));
        SimpleContext ctx = new SimpleContext(store, Collections.emptyList());

        // Act
        ConfigValue result = interceptor.getValue(ctx, "mySecret");

        // Assert – because the lock is not active the secret key should be returned.
        assertNotNull(result);
        assertEquals("mySecret", result.getName());
        assertEquals("value-for-mySecret", result.getValue());
    }

    @Test
    public void testIterateNames_NotLocked_ReturnsAllNames() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("secretA", "secretB"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(false);

        List<String> allNames = Arrays.asList("secretA", "secretB", "normal1", "normal2");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Assert – lock is not active, therefore the iterator should contain *all* names.
        assertThat(result, containsInAnyOrder("secretA", "secretB", "normal1", "normal2"));
    }

    @Test
    public void testIterateNames_Locked_FiltersSecrets() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("secretA", "secretB"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(true);

        List<String> allNames = Arrays.asList("secretA", "secretB", "normal1", "normal2");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Assert – only non‑secret names must be present.
        assertThat(result, containsInAnyOrder("normal1", "normal2"));
        assertThat(result, not(hasItem("secretA")));
        assertThat(result, not(hasItem("secretB")));
    }

    @Test
    public void testIterateNames_Locked_EmptySecretSet_ReturnsAll() throws Exception {
        // Arrange
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(true);

        List<String> allNames = Arrays.asList("any1", "any2");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Assert – with an empty secret set the interceptor must not filter anything.
        assertThat(result, containsInAnyOrder("any1", "any2"));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = SecurityException.class)
    public void testGetValue_Locked_SecretKeyThrowsSecurityException() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("mySecret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(true);

        Map<String, ConfigValue> store = new HashMap<>();
        store.put("mySecret", buildConfigValue("mySecret"));
        SimpleContext ctx = new SimpleContext(store, Collections.emptyList());

        // Act – the interceptor should detect the locked state and raise the
        // SecurityException defined by ConfigMessages.msg.notAllowed(name).
        interceptor.getValue(ctx, "mySecret");
    }

    @Test
    public void testIterateNames_SecretSetEmpty_LockedDoesNotFilter() throws Exception {
        // Arrange
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(true);

        List<String> allNames = Arrays.asList("alpha", "beta");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Assert – because the secret set is empty there is nothing to filter.
        assertThat(result, containsInAnyOrder("alpha", "beta"));
    }

    @Test
    public void testIterateNames_NoSecrets_NotLocked_ReturnsOriginalIteratorInstance() throws Exception {
        // Arrange
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        setSecretKeysLocked(false);

        List<String> allNames = Arrays.asList("x", "y");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);

        // Assert – when there are no secrets the interceptor must delegate directly,
        // therefore the returned iterator should be the same instance as the context's.
        assertSame(ctx.iterateNames(), iterator);
    }

    // -------------------------------------------------------------------------
    //  Utility / sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testConstructor_NullSecretsSet_ShouldAllowEmptySet() {
        // The interceptor does not guard against a null Set, but the public API
        // expects a non‑null argument.  This test verifies that passing an empty
        // (but non‑null) set works as expected.
        Set<String> empty = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(empty);
        assertNotNull(interceptor);
    }
}
