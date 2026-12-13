package io.smallrye.config;
import io.smallrye.config.ConfigValidationException.Problem;


import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Collections;
import java.util.Map;
import java.util.HashMap;

/**
 * JUnit‑4 test suite for {@link LoggingConfigSourceInterceptor}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>normal operation when the interceptor is disabled</li>
 *   <li>normal operation when the interceptor is enabled and a value is found</li>
 *   <li>the “value not found” path (null returned from the context)</li>
 *   <li>behaviour when {@code null} is supplied as the property name</li>
 * </ul>
 * </p>
 *
 * <p>
 * Because the library does not expose public constructors for the
 * {@code ConfigLogging} implementation and we are not allowed to mock
 * library interfaces, the tests deliberately avoid asserting the side‑effects
 * of the logging calls – they only verify the functional contract of
 * {@code getValue(...)} (i.e. the value returned to the caller).
 * </p>
 */
public class LoggingConfigSourceInterceptorTest {

    /** Simple {@link ConfigValue} implementation used only for the tests. */
    private static class SimpleConfigValue extends ConfigValue {
        private final String name;
        private final String value;
        private final String location;

        SimpleConfigValue(String name, String value, String location) {
            this.name = name;
            this.value = value;
            this.location = location;
        }

        @Override public String getName() { return name; }

        @Override public String getValue() { return value; }

        @Override public String getLocation() { return location; }

        // The remaining methods are not needed for the interceptor logic.
        @Override public String getNameProfiled() { return name; }
        @Override public String getRawValue() { return value; }
        @Override public String getProfile() { return null; }
        @Override public String getSourceName() { return null; }
        @Override public int getSourceOrdinal() { return 0; }
        @Override public String getConfigSourceName() { return null; }
        @Override public int getConfigSourceOrdinal() { return 0; }
        @Override public int getConfigSourcePosition() { return 0; }
        @Override public int getLineNumber() { return 0; }
        @Override public String getExtendedExpressionHandler() { return null; }
        @Override public ConfigValue withName(String name) { return new SimpleConfigValue(name, value, location); }
        @Override public ConfigValue withValue(String value) { return new SimpleConfigValue(name, value, location); }
        @Override public ConfigValue withProfile(String profile) { return this; }
        @Override public ConfigValue withConfigSourceName(String configSourceName) { return this; }
        @Override public ConfigValue withConfigSourceOrdinal(int configSourceOrdinal) { return this; }
        @Override public ConfigValue withConfigSourcePosition(int configSourcePosition) { return this; }
        @Override public ConfigValue withLineNumber(int lineNumber) { return this; }
        @Override public ConfigValue withExtendedExpressionHandler(String extendedExpressionHandler) { return this; }
        @Override public ConfigValue noProblems() { return this; }
        @Override public ConfigValue withProblems(java.util.List<Problem> problems) { return this; }
        @Override public ConfigValueBuilder from() { return null; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleConfigValue)) return false;
            SimpleConfigValue that = (SimpleConfigValue) o;
            return name.equals(that.name) && value.equals(that.value) && location.equals(that.location);
        }
        @Override public int hashCode() {
            return name.hashCode() ^ value.hashCode() ^ location.hashCode();
        }
        @Override public String toString() {
            return "SimpleConfigValue{name='" + name + "', value='" + value + "', location='" + location + "'}";
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} used in the tests. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> store;

        TestContext(Map<String, ConfigValue> store) {
            this.store = store != null ? store : Collections.emptyMap();
        }

        @Override
        public ConfigValue proceed(String name) {
            return store.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – simply delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return store.keySet().iterator();
        }
    }

    /**
     * When the interceptor is created with {@code enabled = false}
     * it must delegate straight to the context without attempting any logging.
     */
    @Test
    public void testGetValueWhenInterceptorDisabled() {
        // Arrange
        SimpleConfigValue expected = new SimpleConfigValue("my.prop", "value1", "src");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.prop", expected);
        ConfigSourceInterceptorContext ctx = new TestContext(map);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, "my.prop");

        // Assert
        assertSame("Interceptor disabled – should return the exact ConfigValue from the context",
                expected, actual);
    }

    /**
     * When the interceptor is enabled and the underlying context returns a non‑null value,
     * the same value must be returned to the caller.
     */
    @Test
    public void testGetValueWhenEnabledAndValuePresent() {
        // Arrange
        SimpleConfigValue expected = new SimpleConfigValue("another.prop", "12345", "src");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("another.prop", expected);
        ConfigSourceInterceptorContext ctx = new TestContext(map);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, "another.prop");

        // Assert
        assertSame("Enabled interceptor – should return the value supplied by the context",
                expected, actual);
    }

    /**
     * When the interceptor is enabled but the context cannot find the property
     * (i.e. {@code null} is returned), the interceptor must also return {@code null}.
     */
    @Test
    public void testGetValueWhenEnabledAndValueMissing() {
        // Arrange
        ConfigSourceInterceptorContext ctx = new TestContext(Collections.emptyMap());

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, "missing.prop");

        // Assert
        assertNull("Missing property – interceptor should return null", actual);
    }

    /**
     * The interceptor should tolerate a {@code null} property name.
     * It forwards the call to the context; the test context simply returns {@code null}
     * for any unknown name, so the expected result is {@code null}.
     */
    @Test
    public void testGetValueWithNullName() {
        // Arrange
        ConfigSourceInterceptorContext ctx = new TestContext(Collections.emptyMap());

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue actual = interceptor.getValue(ctx, null);

        // Assert
        assertNull("Null property name – should result in null return value", actual);
    }

    /**
     * Verify that the interceptor does not alter the ConfigValue object
     * returned by the context (i.e. the same instance is propagated).
     */
    @Test
    public void testReturnedInstanceIsUnmodified() {
        // Arrange
        SimpleConfigValue original = new SimpleConfigValue("unchanged.prop", "original", "src");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("unchanged.prop", original);
        ConfigSourceInterceptorContext ctx = new TestContext(map);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        // Act
        ConfigValue returned = interceptor.getValue(ctx, "unchanged.prop");

        // Assert
        assertSame("Interceptor must not create a new ConfigValue – should return the original instance",
                original, returned);
    }
}
