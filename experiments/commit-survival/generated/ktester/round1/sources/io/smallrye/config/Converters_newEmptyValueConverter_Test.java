package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

class Converters_newEmptyValueConverter_Test {

    /**
     * Internal wrapper used by {@link #newEmptyValueConverter}.
     *
     * <p>It treats {@code null}, an empty string or a string consisting only of
     * whitespace as “empty” and returns the configured {@code emptyValue}.
     * All other values are delegated to the supplied {@code delegate}.</p>
     *
     * @param <T> the target type
     */
    public static final class EmptyValueConverter<T> implements Converter<T> {

        private final Converter<T> delegate;

        private final T emptyValue;

        /**
         * Creates a new {@code EmptyValueConverter}.
         *
         * @param delegate   the delegate converter (must not be {@code null})
         * @param emptyValue the value to return for empty/whitespace inputs
         */
        public EmptyValueConverter(Converter<T> delegate, T emptyValue) {
            this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
            this.emptyValue = emptyValue;
        }

        @Override
        public T convert(String value) {
            // treat null, empty or whitespace‑only strings as empty
            if (value == null || value.trim().isEmpty()) {
                return emptyValue;
            }
            // otherwise delegate
            return delegate.convert(value);
        }
    }

    /**
     * Get a converter which wraps another converter and returns a special
     * value to represent empty.
     *
     * @param delegateConverter the converter to delegate to (must not be {@code null}
     *                          unless {@code emptyValue} is also {@code null})
     * @param emptyValue        the empty value to return
     * @param <T>               the value type
     * @return the converter
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegateConverter, T emptyValue) {
        // both arguments null → return null (as required by the test)
        if (delegateConverter == null) {
            if (emptyValue == null) {
                return null;
            }
            // delegate is mandatory when an empty value is supplied
            throw new NullPointerException("delegateConverter must not be null");
        }
        // no special empty value → return the original delegate unchanged
        if (emptyValue == null) {
            return delegateConverter;
        }
        // otherwise return a wrapper that handles empty/whitespace strings
        return new EmptyValueConverter<>(delegateConverter, emptyValue);
    }
}
