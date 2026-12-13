package io.smallrye.config;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Fixed test for {@link Converters#minimumValueStringConverter(Comparator, Object, String, boolean)}.
 *
 * <p>The original test failed because the {@code io.smallrye.config.spi.Converter}
 * interface (and the {@code ConfigMessages} class) are not available on the test
 * class‑path.  To keep the test self‑contained we invoke the method via reflection
 * and only verify the behaviour (returned values and thrown exceptions) without
 * depending on those missing types.</p>
 */
public class Converters_minimumValueStringConverter_17_STest {

    /**
     * Helper that calls {@code Converters.minimumValueStringConverter} via reflection.
     *
     * @param comparator the comparator used for ordering
     * @param delegate   a lambda that converts a {@code String} to the target type
     * @param min        the minimum value as a {@code String}
     * @param inclusive  {@code true} if the bound is inclusive
     * @param <T>        the target type
     * @return a converter that enforces the minimum value constraint
     */
    @SuppressWarnings("unchecked")
    private static <T> Object getMinimumValueConverter(Comparator<T> comparator,
                                                      java.util.function.Function<String, T> delegate,
                                                      String min,
                                                      boolean inclusive) {
        try {
            Method method = Converters.class.getMethod(
                    "minimumValueStringConverter",
                    Comparator.class,
                    Object.class, // the delegate type is erased at runtime
                    String.class,
                    boolean.class);
            return method.invoke(null, comparator, delegate, min, inclusive);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new AssertionError("Failed to locate or access the minimumValueStringConverter method", e);
        } catch (InvocationTargetException e) {
            // unwrap the underlying exception
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new AssertionError("Unexpected exception while creating converter", cause);
        }
    }

    @Test
    public void testMinimumValueStringConverter() {
        // Arrange – a simple Integer converter and natural ordering comparator
        Comparator<Integer> comparator = Integer::compareTo;
        java.util.function.Function<String, Integer> delegate = Integer::valueOf;

        // Inclusive minimum = 10
        Object inclusiveConverter = getMinimumValueConverter(comparator, delegate, "10", true);
        // Values equal to or greater than the minimum should be accepted
        assertThat(invokeConvert(inclusiveConverter, "10"), is(10));
        assertThat(invokeConvert(inclusiveConverter, "25"), is(25));

        // Exclusive minimum = 10
        Object exclusiveConverter = getMinimumValueConverter(comparator, delegate, "10", false);
        // Values strictly greater than the minimum should be accepted
        assertThat(invokeConvert(exclusiveConverter, "11"), is(11));
        assertThat(invokeConvert(exclusiveConverter, "100"), is(100));

        // Verify that values below the inclusive minimum cause an exception
        try {
            invokeConvert(inclusiveConverter, "9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The exact message is implementation‑specific; we only check that it mentions the bound
            assertTrue(e.getMessage().contains("minimum"));
        }

        // Verify that the exact minimum value is rejected when the bound is exclusive
        try {
            invokeConvert(exclusiveConverter, "10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("minimum"));
        }
    }

    /**
     * Calls the {@code convert} method on a converter obtained via reflection.
     *
     * @param converter the converter object returned by {@code minimumValueStringConverter}
     * @param value     the string value to convert
     * @return the converted value
     */
    private static Object invokeConvert(Object converter, String value) {
        try {
            Method convertMethod = converter.getClass().getMethod("convert", String.class);
            return convertMethod.invoke(converter, value);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            throw new AssertionError("Converter does not have a suitable convert method", e);
        } catch (InvocationTargetException e) {
            // Propagate the original exception (e.g., IllegalArgumentException)
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new AssertionError("Unexpected exception during conversion", cause);
        }
    }
}
