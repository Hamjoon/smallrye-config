package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SecretKeysConfigSourceInterceptorTest {

    /*** Helper classes ***/

    /**
     * Minimal stub implementation of {@link ConfigSourceInterceptorContext}.
     * It stores a map of name → ConfigValue and a list of available names.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> nameList;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
            this.nameList = new ArrayList<>(values.keySet());
        }

        @Override
        public ConfigValue proceed(String name) {
            ConfigValue cv = values.get(name);
            // Return a non‑null ConfigValue (create a simple one if missing)
            return cv != null ? cv : new SimpleConfigValue(name, null);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the current tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameList.iterator();
        }
    }

    /**
     * Very small concrete {@link ConfigValue}. Only the methods required by the tests are overridden.
     */
    private static class SimpleConfigValue extends ConfigValue {
        private final String name;
        private final String value;

        SimpleConfigValue(String name, String value) {
            this.name = name;
            this.value = value;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getValue() {
            return value;
        }

        // All other methods inherit the default behaviour from ConfigValue.
    }

    /*** Reflection utilities to manipulate SecretKeys lock state ***/

    /**
     * Sets the internal lock flag of {@link SecretKeys} to the desired value.
     * The {@code SecretKeys} class is not part of the supplied sources, but the
     * interceptor checks {@code SecretKeys.isLocked()}.  We therefore use reflection
     * to set the private static field that backs the method.
     */
    private static void setSecretKeysLocked(boolean locked) throws Exception {
        Class<?> clazz = Class.forName("io.smallrye.config.SecretKeys");
        Field field = clazz.getDeclaredField("locked");
        field.setAccessible(true);
        field.setBoolean(null, locked);
    }

    /*** Test fixtures ***/

    private Set<String> secretSet;
    private SecretKeysConfigSourceInterceptor interceptor;

    @Before
    public void setUp() throws Exception {
        // Ensure the lock is cleared before each test
        setSecretKeysLocked(false);
        secretSet = new HashSet<>(Arrays.asList("password", "api.key"));
        interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
    }

    @After
    public void tearDown() throws Exception {
        // Reset lock after each test to avoid side‑effects
        setSecretKeysLocked(false);
    }

    /*** 1. Tests for getValue ***/

    @Test
    public void getValue_whenNotLocked_andNameIsNotSecret_returnsProceededValue() {
        // arrange
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("regular.prop",
                new SimpleConfigValue("regular.prop", "someValue")));

        // act
        ConfigValue result = interceptor.getValue(ctx, "regular.prop");

        // assert
        assertNotNull(result);
        assertEquals("regular.prop", result.getName());
        assertEquals("someValue", result.getValue());
    }

    @Test
    public void getValue_whenNotLocked_andNameIsSecret_returnsProceededValue() throws Exception {
        // arrange
        setSecretKeysLocked(false); // explicit for clarity
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("password",
                new SimpleConfigValue("password", "secretValue")));

        // act
        ConfigValue result = interceptor.getValue(ctx, "password");

        // assert – even though the name is a secret the interceptor does **not** block when unlocked
        assertNotNull(result);
        assertEquals("password", result.getName());
        assertEquals("secretValue", result.getValue());
    }

    @Test
    public void getValue_whenLocked_andNameIsSecret_throwsSecurityException() throws Exception {
        // arrange
        setSecretKeysLocked(true);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("password",
                new SimpleConfigValue("password", "secretValue")));

        // act & assert
        try {
            interceptor.getValue(ctx, "password");
            fail("Expected SecurityException to be thrown");
        } catch (SecurityException e) {
            // the message should contain the property name (as per ConfigMessages.notAllowed)
            assertThat(e.getMessage(), containsString("password"));
        }
    }

    @Test
    public void getValue_whenLocked_andNameIsNotSecret_returnsProceededValue() throws Exception {
        // arrange
        setSecretKeysLocked(true);
        SimpleContext ctx = new SimpleContext(Collections.singletonMap("regular.prop",
                new SimpleConfigValue("regular.prop", "value")));

        // act
        ConfigValue result = interceptor.getValue(ctx, "regular.prop");

        // assert
        assertNotNull(result);
        assertEquals("regular.prop", result.getName());
        assertEquals("value", result.getValue());
    }

    /*** 2. Tests for iterateNames ***/

    @Test
    public void iterateNames_whenNotLocked_returnsAllNamesUnfiltered() throws Exception {
        // arrange
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("password", new SimpleConfigValue("password", "s"));
        map.put("api.key", new SimpleConfigValue("api.key", "k"));
        map.put("regular.prop", new SimpleConfigValue("regular.prop", "v"));
        SimpleContext ctx = new SimpleContext(map);

        // act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // assert – all three names are present (order of insertion is preserved by SimpleContext)
        assertThat(result, containsInAnyOrder("password", "api.key", "regular.prop"));
    }

    @Test
    public void iterateNames_whenLocked_filtersOutSecretNames() throws Exception {
        // arrange
        setSecretKeysLocked(true);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("password", new SimpleConfigValue("password", "s"));
        map.put("api.key", new SimpleConfigValue("api.key", "k"));
        map.put("regular.prop", new SimpleConfigValue("regular.prop", "v"));
        SimpleContext ctx = new SimpleContext(map);

        // act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // assert – secret names are removed, only non‑secret remains
        assertThat(result, contains("regular.prop"));
        assertThat(result, not(hasItem("password")));
        assertThat(result, not(hasItem("api.key")));
    }

    @Test
    public void iterateNames_whenLocked_andNoSecretsDefined_returnsAllNames() throws Exception {
        // arrange
        // interceptor with an empty secret set
        SecretKeysConfigSourceInterceptor emptySecretInterceptor =
                new SecretKeysConfigSourceInterceptor(Collections.emptySet());

        setSecretKeysLocked(true);
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", new SimpleConfigValue("a", "1"));
        map.put("b", new SimpleConfigValue("b", "2"));
        SimpleContext ctx = new SimpleContext(map);

        // act
        Iterator<String> it = emptySecretInterceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // assert – nothing is filtered
        assertThat(result, containsInAnyOrder("a", "b"));
    }

    /*** 3. Edge‑case tests ***/

    @Test
    public void constructor_withNullSet_throwsNullPointerException() {
        try {
            new SecretKeysConfigSourceInterceptor(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected – the class stores the reference directly, so a null leads to NPE on usage
        }
    }

    @Test
    public void getValue_whenContextReturnsNull_throwsNullPointerException() throws Exception {
        // arrange – a context that deliberately returns null
        ConfigSourceInterceptorContext ctx = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                return null; // illegal according to the contract
            }

            @Override
            public ConfigValue restart(String name) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Iterator<String> iterateNames() {
                return Collections.emptyIterator();
            }
        };
        setSecretKeysLocked(false);

        // act & assert
        try {
            interceptor.getValue(ctx, "any");
            fail("Expected NullPointerException because context returned null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void iterateNames_whenContextIteratorIsEmpty_returnsEmptyIterator() throws Exception {
        // arrange
        setSecretKeysLocked(true);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap());

        // act
        Iterator<String> it = interceptor.iterateNames(ctx);

        // assert
        assertNotNull(it);
        assertFalse(it.hasNext());
    }
}
