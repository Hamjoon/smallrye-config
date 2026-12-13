package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple stub for the static SecretKeys utility used by the class under test. */
    public static class SecretKeys {
        private static boolean locked = false;

        public static boolean isLocked() {
            return locked;
        }

        public static void setLocked(boolean value) {
            locked = value;
        }
    }

    /** Minimal implementation of ConfigMessages that only provides the notAllowed method. */
    public static class SimpleConfigMessages implements ConfigMessages {
        public static final SimpleConfigMessages INSTANCE = new SimpleConfigMessages();

        @Override
        public SecurityException notAllowed(String name) {
            return new SecurityException("Access to secret key '" + name + "' is not allowed");
        }

        // All other methods are not needed for the tests; they throw UnsupportedOperationException.
        private <T> T unsupported() { throw new UnsupportedOperationException(); }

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
        @Override public IllegalArgumentException expressionExpansionTooDepth(String name) { return unsupported(); }
        @Override public IllegalArgumentException malformedUUID(Throwable cause, String malformedUUID) { return unsupported(); }
        @Override public java.util.NoSuchElementException mappingNotFound(String className) { return unsupported(); }
        @Override public java.util.NoSuchElementException mappingPrefixNotFound(String className, String prefix) { return unsupported(); }
        @Override public NumberFormatException integerExpected(String value) { return unsupported(); }
        @Override public NumberFormatException longExpected(String value) { return unsupported(); }
        @Override public NumberFormatException doubleExpected(String value) { return unsupported(); }
        @Override public NumberFormatException floatExpected(String value) { return unsupported(); }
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
    }

    /** Simple ConfigSourceInterceptorContext implementation that stores a map of name → ConfigValue. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> store;
        private final List<String> nameOrder; // to preserve iteration order

        SimpleContext(Map<String, String> nameToValue) {
            this.store = new LinkedHashMap<>();
            this.nameOrder = new ArrayList<>();
            for (Map.Entry<String, String> e : nameToValue.entrySet()) {
                ConfigValue cv = ConfigValue.builder()
                                            .withName(e.getKey())
                                            .withValue(e.getValue())
                                            .build();
                store.put(e.getKey(), cv);
                nameOrder.add(e.getKey());
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            ConfigValue cv = store.get(name);
            if (cv == null) {
                // The real implementation would throw, but for the test we return null to keep things simple.
                return null;
            }
            return cv;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameOrder.iterator();
        }
    }

    /** Initialise the static ConfigMessages field used by SecretKeysConfigSourceInterceptor. */
    static {
        // The interface defines a static field `msg`; we set it to our simple implementation.
        ConfigMessages.msg = SimpleConfigMessages.INSTANCE;
    }

    @Test
    public void testGetValue_Unlocked_AllowsAccess() {
        // Arrange
        SecretKeys.setLocked(false);
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> data = new HashMap<>();
        data.put("my.secret", "top-secret-value");
        data.put("regular.key", "normal-value");
        SimpleContext context = new SimpleContext(data);

        // Act & Assert – secret key when unlocked should be returned normally
        ConfigValue resultSecret = interceptor.getValue(context, "my.secret");
        assertNotNull("Result for secret key should not be null when unlocked", resultSecret);
        assertEquals("top-secret-value", resultSecret.getValue());

        // Act & Assert – regular key should also be returned normally
        ConfigValue resultRegular = interceptor.getValue(context, "regular.key");
        assertNotNull("Result for regular key should not be null", resultRegular);
        assertEquals("normal-value", resultRegular.getValue());
    }

    @Test
    public void testGetValue_Locked_SecretKeyThrows() {
        // Arrange
        SecretKeys.setLocked(true);
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> data = new HashMap<>();
        data.put("my.secret", "top-secret-value");
        SimpleContext context = new SimpleContext(data);

        // Act & Assert – accessing a secret key while locked must throw SecurityException
        try {
            interceptor.getValue(context, "my.secret");
            fail("Expected SecurityException when accessing a locked secret key");
        } catch (SecurityException e) {
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("my.secret"));
        }

        // Accessing a non‑secret key while locked should succeed
        data.put("regular.key", "normal-value");
        ConfigValue result = interceptor.getValue(context, "regular.key");
        assertNotNull(result);
        assertEquals("normal-value", result.getValue());
    }

    @Test
    public void testIterateNames_Locked_FiltersSecrets() {
        // Arrange
        SecretKeys.setLocked(true);
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret1", "secret2"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> data = new LinkedHashMap<>();
        data.put("alpha", "a");
        data.put("secret1", "s1");
        data.put("beta", "b");
        data.put("secret2", "s2");
        SimpleContext context = new SimpleContext(data);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Assert – only non‑secret names should be present, order must be preserved
        List<String> expected = Arrays.asList("alpha", "beta");
        assertEquals(expected, result);
    }

    @Test
    public void testIterateNames_Unlocked_ReturnsAllNames() {
        // Arrange
        SecretKeys.setLocked(false);
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret1"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> data = new LinkedHashMap<>();
        data.put("first", "1");
        data.put("secret1", "s");
        data.put("second", "2");
        SimpleContext context = new SimpleContext(data);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Assert – all names are returned unchanged
        List<String> expected = Arrays.asList("first", "secret1", "second");
        assertEquals(expected, result);
    }

    @Test
    public void testIterateNames_Locked_WithEmptySecretSet_ReturnsAllNames() {
        // Arrange
        SecretKeys.setLocked(true);
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, String> data = new LinkedHashMap<>();
        data.put("x", "xval");
        data.put("y", "yval");
        SimpleContext context = new SimpleContext(data);

        // Act
        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> result = new ArrayList<>();
        iterator.forEachRemaining(result::add);

        // Assert – with no secrets defined, the iterator should contain everything
        List<String> expected = Arrays.asList("x", "y");
        assertEquals(expected, result);
    }
}
