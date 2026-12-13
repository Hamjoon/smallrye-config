package io.smallrye.config;
import io.smallrye.config._private.ConfigMessages;


import java.util.*;
import java.lang.reflect.Field;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SecretKeysConfigSourceInterceptorTest {

    /* -------------------------------------------------
     * Helper classes to control static behaviour of
     * SecretKeys and ConfigMessages which are otherwise
     * hidden inside the library.
     * ------------------------------------------------- */

    /** Simple stand‑in for the library's SecretKeys utility. */
    public static class SecretKeys {
        private static boolean locked = false;

        public static boolean isLocked() {
            return locked;
        }

        public static void lock() {
            locked = true;
        }

        public static void unlock() {
            locked = false;
        }
    }

    /** Minimal implementation of ConfigMessages used only for
     *  the notAllowed(String) method that the interceptor calls. */
    public static class TestConfigMessages implements ConfigMessages {
        @Override
        public SecurityException notAllowed(String name) {
            return new SecurityException("Access to secret key '" + name + "' is not allowed");
        }

        // All other methods throw UnsupportedOperationException – they are never used in the tests.
        private static <T> T unsupported() { throw new UnsupportedOperationException(); }

        @Override public ConfigMessages msg() { return unsupported(); }
        @Override public IllegalStateException fileNotFound(String fileName) { return unsupported(); }
        @Override public IllegalStateException failedToLoadConfig(Throwable throwable) { return unsupported(); }
        @Override public IllegalArgumentException failedCharacterConversion(String value) { return unsupported(); }
        @Override public IllegalStateException singleTypeConverter(String className) { return unsupported(); }
        @Override public IllegalArgumentException notArrayType(String arrayType) { return unsupported(); }
        @Override public IllegalArgumentException valueNotMatchPattern(java.util.regex.Pattern pattern, String value) { return unsupported(); }
        @Override public IllegalArgumentException lessThanMinimumValue(Object minimum, String value) { return unsupported(); }
        @Override public IllegalArgumentException lessThanEqualToMinimumValue(Object minimum, String value) { return unsupported(); }
        @Override public IllegalArgumentException greaterThanMaximumValue(Object maximum, String value) { return unsupported(); }
        @Override public IllegalArgumentException greaterThanEqualToMaximumValue(Object maximum, String value) { return unsupported(); }
        @Override public java.io.InvalidObjectException unknownConverterId(int id) { return unsupported(); }
        @Override public java.util.NoSuchElementException expandingElementNotFound(String key, String valueName) { return unsupported(); }
        @Override public IllegalStateException unableToAddConverter(Converter<?> converter) { return unsupported(); }
        @Override public IllegalArgumentException noRegisteredConverter(Class<?> type) { return unsupported(); }
        @Override public String propertyNotFound(String name) { return unsupported(); }
        @Override public IllegalStateException noConfigForClassloader() { return unsupported(); }
        @Override public IllegalArgumentException configIsNull() { return unsupported(); }
        @Override public IllegalStateException configAlreadyRegistered() { return unsupported(); }
        @Override public IllegalArgumentException malformedEncoding() { return unsupported(); }
        @Override public IllegalArgumentException constructorConverterFailure(Throwable cause) { return unsupported(); }
        @Override public IllegalArgumentException staticMethodConverterFailure(Throwable cause) { return unsupported(); }
        @Override public IllegalArgumentException classConverterNotFound(Throwable cause, String className) { return unsupported(); }
        @Override public IllegalArgumentException unknownHost(Throwable cause, String host) { return unsupported(); }
        @Override public IllegalArgumentException unknownArrayType() { return unsupported(); }
        @Override public java.lang.NumberFormatException integerExpected(String value) { return unsupported(); }
        @Override public java.lang.NumberFormatException longExpected(String value) { return unsupported(); }
        @Override public java.lang.NumberFormatException doubleExpected(String value) { return unsupported(); }
        @Override public java.lang.NumberFormatException floatExpected(String value) { return unsupported(); }
        @Override public IllegalArgumentException schemeNotSupported(String scheme) { return unsupported(); }
        @Override public IllegalArgumentException uriSyntaxInvalid(Throwable cause, String uri) { return unsupported(); }
        @Override public IllegalArgumentException failedToLoadResource(Throwable cause, String location) { return unsupported(); }
        @Override public IllegalArgumentException getTypeNotSupportedForUnwrapping(Class<?> type) { return unsupported(); }
        @Override public NullPointerException converterNullValue() { return unsupported(); }
        @Override public IllegalArgumentException noRawType(java.lang.reflect.Type type) { return unsupported(); }
        @Override public IllegalArgumentException converterException(Throwable converterException, String configProperty, String configValue, String causeMessage) { return unsupported(); }
        @Override public java.util.NoSuchElementException propertyEmptyString(String configPropertyName, String converter) { return unsupported(); }
        @Override public java.util.NoSuchElementException converterReturnedNull(String configPropertyName, String configValue, String converter) { return unsupported(); }
        @Override public java.util.NoSuchElementException valueNotMatchMapFormat(String value) { return unsupported(); }
        @Override public IllegalStateException mappingAnnotationNotSupportedInClass(Class<?> type) { return unsupported(); }
        @Override public IllegalStateException propertiesAnnotationNotSupportedInInterface(Class<?> type) { return unsupported(); }
        @Override public IllegalArgumentException classIsNotAMapping(Class<?> type) { return unsupported(); }
        @Override public java.util.NoSuchElementException secretKeyHandlerNotFound(String handler) { return unsupported(); }
        @Override public IllegalStateException ambiguousMapping(String path, String amb1, String amb2) { return unsupported(); }
        @Override public IllegalArgumentException explicitNameInUnnamed(String name, String key) { return unsupported(); }
        @Override public IllegalArgumentException cannotConvertEnum(String value, Class<?> enumType, String values) { return unsupported(); }
        @Override public IllegalStateException propertyDoesNotMapToAnyRoot(String name, String location) { return unsupported(); }
        @Override public IllegalStateException couldNotGenerateMapping(Throwable throwable) { return unsupported(); }
    }

    /** Simple concrete implementation of ConfigSourceInterceptorContext used for the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, String> data;

        SimpleContext(Map<String, String> data) {
            this.data = new LinkedHashMap<>(data); // preserve order for iterator tests
        }

        @Override
        public ConfigValue proceed(String name) {
            if (!data.containsKey(name)) {
                // Simulate a missing property – return null to keep the test simple.
                return null;
            }
            return ConfigValue.builder()
                    .withName(name)
                    .withValue(data.get(name))
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for current tests – delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return data.keySet().iterator();
        }
    }

    /** Utility to replace the static ConfigMessages.msg instance with our test implementation. */
    private static void installTestConfigMessages() throws Exception {
        Field msgField = ConfigMessages.class.getDeclaredField("msg");
        msgField.setAccessible(true);
        msgField.set(null, new TestConfigMessages());
    }

    /** --------------------------------------------------------------------
     *  1.  Public API extraction (for documentation purposes)
     *  --------------------------------------------------------------------
     *
     *  Constructors
     *  - SecretKeysConfigSourceInterceptor(Set<String> secrets)
     *
     *  Methods
     *  - ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *  - Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     */

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testGetValueWhenNotLockedAndNameIsNotSecret() throws Exception {
        // Arrange
        SecretKeys.unlock(); // ensure unlocked state
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> backing = new HashMap<>();
        backing.put("regular.key", "regularValue");
        SimpleContext ctx = new SimpleContext(backing);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "regular.key");

        // Assert
        assertNotNull(result);
        assertEquals("regular.key", result.getName());
        assertEquals("regularValue", result.getValue());
    }

    @Test
    public void testIterateNamesWhenNotLockedReturnsAllNames() throws Exception {
        // Arrange
        SecretKeys.unlock();
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret1", "secret2"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("a", "1");
        backing.put("secret1", "s1");
        backing.put("b", "2");
        SimpleContext ctx = new SimpleContext(backing);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        // Assert
        assertThat(names, contains("a", "secret1", "b"));
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests (locked mode)
     *  --------------------------------------------------------------------
     */

    @Test
    public void testGetValueWhenLockedAndNameIsSecretThrowsSecurityException() throws Exception {
        // Arrange
        SecretKeys.lock(); // lock the secret‑key system
        installTestConfigMessages(); // inject test ConfigMessages implementation

        Set<String> secretSet = new HashSet<>(Arrays.asList("confidential"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> backing = new HashMap<>();
        backing.put("confidential", "topSecret");
        SimpleContext ctx = new SimpleContext(backing);

        // Act & Assert
        try {
            interceptor.getValue(ctx, "confidential");
            fail("Expected SecurityException to be thrown");
        } catch (SecurityException e) {
            assertThat(e.getMessage(), containsString("confidential"));
        } finally {
            SecretKeys.unlock(); // clean up for other tests
        }
    }

    @Test
    public void testIterateNamesWhenLockedFiltersOutSecretNames() throws Exception {
        // Arrange
        SecretKeys.lock();
        Set<String> secretSet = new HashSet<>(Arrays.asList("secretX", "secretY"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("alpha", "A");
        backing.put("secretX", "SX");
        backing.put("beta", "B");
        backing.put("secretY", "SY");
        SimpleContext ctx = new SimpleContext(backing);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        // Assert
        assertThat(names, contains("alpha", "beta"));
        assertFalse("Filtered iterator must not contain secretX", names.contains("secretX"));
        assertFalse("Filtered iterator must not contain secretY", names.contains("secretY"));

        // Cleanup
        SecretKeys.unlock();
    }

    @Test
    public void testIterateNamesWhenLockedAndNoSecretsReturnsAllNames() throws Exception {
        // Arrange
        SecretKeys.lock();
        Set<String> secretSet = Collections.emptySet(); // no secrets defined
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> backing = new LinkedHashMap<>();
        backing.put("one", "1");
        backing.put("two", "2");
        SimpleContext ctx = new SimpleContext(backing);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        // Assert
        assertThat(names, contains("one", "two"));

        // Cleanup
        SecretKeys.unlock();
    }

    /** --------------------------------------------------------------------
     *  4.  Additional edge cases
     *  --------------------------------------------------------------------
     */

    @Test
    public void testGetValueWithNullNamePropagatesToContext() throws Exception {
        // Arrange
        SecretKeys.unlock();
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> backing = new HashMap<>();
        // No entry for null key – the context will return null
        SimpleContext ctx = new SimpleContext(backing);

        // Act
        ConfigValue result = interceptor.getValue(ctx, null);

        // Assert
        assertNull("When context returns null, interceptor should also return null", result);
    }

    @Test
    public void testGetValueWhenLockedButNameIsNotSecretWorksNormally() throws Exception {
        // Arrange
        SecretKeys.lock();
        installTestConfigMessages(); // still needed because ConfigMessages.msg is accessed even if not used
        Set<String> secretSet = new HashSet<>(Arrays.asList("secretOnly"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> backing = new HashMap<>();
        backing.put("normal.key", "normalValue");
        SimpleContext ctx = new SimpleContext(backing);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "normal.key");

        // Assert
        assertNotNull(result);
        assertEquals("normal.key", result.getName());
        assertEquals("normalValue", result.getValue());

        // Cleanup
        SecretKeys.unlock();
    }
}
