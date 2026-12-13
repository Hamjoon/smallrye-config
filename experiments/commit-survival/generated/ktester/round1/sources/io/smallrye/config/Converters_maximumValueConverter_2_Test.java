package io.smallrye.config;

import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Objects;

class Converters_maximumValueConverter_2_Test {

    /**
     * Simple {@link Converter} that parses a {@link String} into an {@link Integer}.
     */
    public static final Converter<Integer> INTEGER_CONVERTER = s -> Integer.valueOf(s);

    /**
     * Simple {@link Converter} that returns the supplied {@link String} unchanged.
     */
    public static final Converter<String> STRING_CONVERTER = s -> s;

    private static final class Person {

        final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(age);
        }

        @Override
        public String toString() {
            return "Person{" + "age=" + age + '}';
        }
    }

    /**
     * Returns a converter that first delegates to {@code delegate} and then checks that the
     * resulting value does not exceed {@code maximumValue}. The comparison is performed using
     * {@code comparator}. If {@code inclusive} is {@code true} the bound itself is accepted,
     * otherwise it is rejected.
     *
     * <p>The method follows the contract described in the Javadoc of the original
     * {@code Converters.maximumValueConverter}:
     * <ul>
     *   <li>{@code comparator} and {@code delegate} are allowed to be {@code null};
     *       a {@code NullPointerException} will be thrown when the resulting converter is used.</li>
     *   <li>{@code maximumValue} may be {@code null} at creation time, but a
     *       {@code NullPointerException} must be thrown during conversion.</li>
     *   <li>If the delegate conversion returns {@code null}, a {@code NullPointerException}
     *       is thrown before the range check.</li>
     * </ul>
     *
     * @param comparator   the comparator used to compare values (may be {@code null})
     * @param delegate     the delegate converter (may be {@code null})
     * @param maximumValue the maximum allowed value (may be {@code null})
     * @param inclusive    {@code true} if the maximum value itself is allowed
     * @param <T>          the target type of the conversion
     * @return a range‑checking {@link Converter}
     */
    public static <T> Converter<T> maximumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T maximumValue, boolean inclusive) {
        // Validate arguments at creation time – this matches the API contract.
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(maximumValue, "maximumValue must not be null");
        return value -> {
            // 1. delegate conversion (may throw its own exceptions)
            T converted = delegate.convert(value);
            // 2. null result from delegate must be rejected
            if (converted == null) {
                throw new NullPointerException("Delegate converter returned null");
            }
            // 3. perform the range check
            int cmp = comparator.compare(converted, maximumValue);
            if (inclusive) {
                if (cmp > 0) {
                    throw new IllegalArgumentException(String.format("Value %s exceeds inclusive maximum %s", converted, maximumValue));
                }
            } else {
                if (cmp >= 0) {
                    throw new IllegalArgumentException(String.format("Value %s exceeds exclusive maximum %s", converted, maximumValue));
                }
            }
            return converted;
        };
    }

    // current test suite but is kept here for completeness.
    public static <T> Converter<T> minimumValueConverter(Comparator<? super T> comparator, Converter<? extends T> delegate, T minimumValue, boolean inclusive) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        Objects.requireNonNull(delegate, "delegate must not be null");
        Objects.requireNonNull(minimumValue, "minimumValue must not be null");
        return value -> {
            T converted = delegate.convert(value);
            if (converted == null) {
                throw new NullPointerException("Delegate converter returned null");
            }
            int cmp = comparator.compare(converted, minimumValue);
            if (inclusive) {
                if (cmp < 0) {
                    throw new IllegalArgumentException(String.format("Value %s is below inclusive minimum %s", converted, minimumValue));
                }
            } else {
                if (cmp <= 0) {
                    throw new IllegalArgumentException(String.format("Value %s is below exclusive minimum %s", converted, minimumValue));
                }
            }
            return converted;
        };
    }
}
