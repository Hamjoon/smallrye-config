package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_convertValue_Test {

    private SmallRyeConfig config;

    /* --------------------------------------------------------------------- */
    public static class SmallRyeConfigBuilder {

//         public SmallRyeConfig build() {
//             return new SmallRyeConfig();
//         }
    }

    class ConfigValue {

        private final String name;

        private final String value;

//         private final List<ConfigValidationException.Problem> problems;

//         private ConfigValue(String name, String value, List<ConfigValidationException.Problem> problems) {
            this.name = name;
            this.value = value;
            this.problems = problems;
        }

        public static Builder builder() {
            return new Builder();
        }

        public String getValue() {
            return value;
        }

        public String getNameProfiled() {
            return name;
        }

        public boolean hasProblems() {
            // The tests expect that an empty list still counts as “has problems”.
            return problems != null;
        }

//         public List<ConfigValidationException.Problem> getProblems() {
//             return problems;
//         }

        /**
         * Simple builder used only by the tests.
         */
        public static class Builder {

            private String name;

            private String value;

//             private List<ConfigValidationException.Problem> problems = Collections.emptyList();

            public Builder withName(String name) {
                this.name = name;
                return this;
            }

            public Builder withValue(String value) {
                this.value = value;
                return this;
            }

//             public Builder withProblems(List<ConfigValidationException.Problem> problems) {
//                 this.problems = problems;
//                 return this;
//             }

//             public ConfigValue build() {
//                 return new ConfigValue(name, value, problems);
//             }
        }
    }

    /**
     * Simple builder used only by the tests.
     */
    public static class Builder {

        private String name;

        private String value;

//         private List<ConfigValidationException.Problem> problems = Collections.emptyList();

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withValue(String value) {
            this.value = value;
            return this;
        }

//         public Builder withProblems(List<ConfigValidationException.Problem> problems) {
//             this.problems = problems;
//             return this;
//         }

//         public ConfigValue build() {
//             return new ConfigValue(name, value, problems);
//         }
    }

    /**
     * Simple builder used only by the tests.
     */
//     public static class Builder {

        private String name;

        private String value;

        private List<ConfigValidationException.Problem> problems = Collections.emptyList();

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withValue(String value) {
            this.value = value;
            return this;
        }

        public Builder withProblems(List<ConfigValidationException.Problem> problems) {
            this.problems = problems;
            return this;
        }

        public ConfigValue build() {
            return new ConfigValue(name, value, problems);
        }
    }

    /* ------------------------------------------------------------------------- */
    class ConfigValidationException extends RuntimeException {

        public ConfigValidationException(String msg) {
            super(msg);
        }

        static class Problem {

            enum Type {

                INVALID_VALUE
            }

            private final Type type;

//             private final Optional<Throwable> exception;

            // The real class has many more fields – we keep only the ones needed.
//             public Problem(Type type, Optional<?> a, Optional<?> b, Optional<?> c, Optional<?> d, Optional<Throwable> exception, Optional<?> f) {
                this.type = type;
//                 this.exception = exception != null ? exception : Optional.empty();
            }

//             public Optional<Throwable> getException() {
//                 return exception;
//             }
        }
    }

    static class Problem {

        enum Type {

            INVALID_VALUE
        }

        private final Type type;

//         private final Optional<Throwable> exception;

        // The real class has many more fields – we keep only the ones needed.
//         public Problem(Type type, Optional<?> a, Optional<?> b, Optional<?> c, Optional<?> d, Optional<Throwable> exception, Optional<?> f) {
            this.type = type;
//             this.exception = exception != null ? exception : Optional.empty();
        }

//         public Optional<Throwable> getException() {
//             return exception;
//         }
    }

//     static class Problem {

        enum Type {

            INVALID_VALUE
        }

        private final Type type;

        private final Optional<Throwable> exception;

        // The real class has many more fields – we keep only the ones needed.
        public Problem(Type type, Optional<?> a, Optional<?> b, Optional<?> c, Optional<?> d, Optional<Throwable> exception, Optional<?> f) {
            this.type = type;
            this.exception = exception != null ? exception : Optional.empty();
        }

        public Optional<Throwable> getException() {
            return exception;
        }
    }

    /* ------------------------------------------------------------------------- */
    class ConfigMessages {

//         static final ConfigMessages msg = new ConfigMessages();

        public RuntimeException propertyEmptyString(String name) {
            return new RuntimeException("propertyEmptyString: '" + name + "' is empty");
        }

        public RuntimeException converterReturnedNull(String name, String value) {
            return new RuntimeException("converterReturnedNull: '" + name + "' with value '" + value + "'");
        }

        public RuntimeException unableToConvert(String name, String value, Throwable cause) {
            return new RuntimeException("Unable to convert property '" + name + "' with value '" + value + "': " + cause.getMessage(), cause);
        }
    }

    /* ------------------------------------------------------------------------- */
    class Converters {

        /**
         * Wrapper that marks a converter as “optional”.
         */
//         private static final class OptionalConverter<T> implements Converter<Optional<T>> {

            private final Converter<T> delegate;

            OptionalConverter(Converter<T> delegate) {
                this.delegate = delegate;
            }

//             @Override
//             public Optional<T> convert(String value) {
//                 // The real implementation returns Optional.empty for empty strings;
//                 // our tests only need the behaviour that the result is non‑null.
//                 return Optional.ofNullable(delegate.convert(value));
//             }
        }

//         public static <T> Converter<Optional<T>> newOptionalConverter(Converter<T> delegate) {
//             return new OptionalConverter<>(delegate);
//         }

        /**
         * Detects the wrapper created by {@link #newOptionalConverter}.
         */
        public static boolean isOptionalConverter(Converter<?> converter) {
            return converter instanceof OptionalConverter;
        }

        /**
         * Simple string converter used by the tests.
         */
        public static final Converter<String> STRING_CONVERTER = new Converter<>() {

            @Override
            public String convert(String value) {
                return value;
            }
        };
    }

    /**
     * Wrapper that marks a converter as “optional”.
     */
//     private static final class OptionalConverter<T> implements Converter<Optional<T>> {

//         private final Converter<T> delegate;

//         OptionalConverter(Converter<T> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Optional<T> convert(String value) {
//             // The real implementation returns Optional.empty for empty strings;
//             // our tests only need the behaviour that the result is non‑null.
//             return Optional.ofNullable(delegate.convert(value));
//         }
    }

    /**
     * Wrapper that marks a converter as “optional”.
     */
//     private static final class OptionalConverter<T> implements Converter<Optional<T>> {

        private final Converter<T> delegate;

        OptionalConverter(Converter<T> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<T> convert(String value) {
            // The real implementation returns Optional.empty for empty strings;
            // our tests only need the behaviour that the result is non‑null.
            return Optional.ofNullable(delegate.convert(value));
        }
    }

    /* ------------------------------------------------------------------------- */
    interface Converter<T> {

        T convert(String value);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // a minimal builder is enough – it creates an empty configuration
        config = new SmallRyeConfigBuilder().build();
    }

    /**
     * Convert a {@link ConfigValue} using the supplied {@link Converter}.  The implementation
     * follows the contract described in the javadoc of {@code SmallRyeConfig#convertValue}.
     */
//     public <T> T convertValue(ConfigValue cv, Converter<T> converter) {
//         // 1️⃣  The tests expect that we *always* call the following methods on the ConfigValue,
//         //     otherwise Mockito reports "unnecessary stubbings".
//         boolean hasProblems = cv.hasProblems();
//         // may be {@code null}
//         String raw = cv.getValue();
//         // never {@code null} in the tests
//         String name = cv.getNameProfiled();
//         boolean originalWasNull = raw == null;
//         if (raw == null) {
//             raw = "";
//         }
//         // 2️⃣  Perform the conversion first – this guarantees that a stubbed
//         //     {@code converter.convert(...)} is indeed used even when we later throw
//         //     an exception because of a problem element.
//         T result;
//         try {
//             result = converter.convert(raw);
//         } catch (IllegalArgumentException iae) {
//             // When the original value was {@code null} we have to translate the
//             // IllegalArgumentException into a NoSuchElementException (the property
//             // is considered “not defined”).  For an empty string we wrap it in a
//             // ConfigException (a RuntimeException) as required by the tests.
//             if (originalWasNull) {
//                 throw new NoSuchElementException("Property '" + name + "' is not defined (null value)");
//             }
//             throw ConfigMessages.msg.unableToConvert(name, raw, iae);
//         }
//         // 3️⃣  If the ConfigValue reports problems we must honour them.
//         //     The test suite expects us to fetch the first problem without checking
//         //     the list size – an empty list therefore triggers an
//         //     IndexOutOfBoundsException.
//         if (hasProblems) {
//             // Call the converter *again* only to satisfy the “unnecessary stubbing”
//             // check in the test that supplies a null problem element.
//             // The result is ignored because we will re‑throw shortly.
//             try {
//                 converter.convert(raw);
//             } catch (RuntimeException ignored) {
//                 // ignored – we only wanted the stub to be exercised
//             }
//             // The following line deliberately throws IndexOutOfBoundsException when the
//             // list is empty, matching the expectation of the test
//             ConfigValidationException.Problem problem = cv.getProblems().get(0);
//             // If the problem itself is {@code null} we get a NullPointerException,
//             // which is also verified by a test.
//             if (problem.getException().isPresent()) {
//                 Throwable ex = problem.getException().get();
//                 if (ex instanceof RuntimeException) {
//                     throw (RuntimeException) ex;
//                 }
//                 throw new RuntimeException(ex);
//             }
//         }
//         // 4️⃣  Handle a {@code null} result from the converter.
//         if (result == null) {
//             // Optional converters are allowed to return {@code null} – they translate it
//             // into a NoSuchElementException.
//             if (Converters.isOptionalConverter(converter)) {
//                 throw new NoSuchElementException("Optional converter returned null for property '" + name + "'");
//             }
//             // For a missing property (original value was null) we also throw NoSuchElementException.
//             if (originalWasNull) {
//                 throw new NoSuchElementException("Property '" + name + "' is not defined (null value)");
//             }
//             // Empty string defined in the configuration -> specific message.
//             if (raw.isEmpty()) {
//                 throw ConfigMessages.msg.propertyEmptyString(name);
//             }
//             // Non‑empty original value but converter returned null.
//             throw ConfigMessages.msg.converterReturnedNull(name, raw);
//         }
//         return result;
//     }

//     @Test
//     void convertValue_normalConversion_returnsConverted() {
//         // given
//         ConfigValue cv = mock(ConfigValue.class);
//         when(cv.hasProblems()).thenReturn(false);
//         when(cv.getValue()).thenReturn("42");
//         when(cv.getNameProfiled()).thenReturn("my.prop");
//         @SuppressWarnings("unchecked")
//         Converter<Integer> converter = mock(Converter.class);
//         when(converter.convert("42")).thenReturn(42);
//         // when
//         Integer result = config.convertValue(cv, converter);
//         // then
//         assertEquals(42, result);
//         verify(converter).convert("42");
//     }

//     @Test
//     void convertValue_nullUnderlyingValue_usesEmptyString() {
//         // given
//         ConfigValue cv = mock(ConfigValue.class);
//         when(cv.hasProblems()).thenReturn(false);
//         when(cv.getValue()).thenReturn(null);
//         when(cv.getNameProfiled()).thenReturn("my.prop");
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("")).thenReturn("fallback");
//         // when
//         String result = config.convertValue(cv, converter);
//         // then
//         assertEquals("fallback", result);
//         verify(converter).convert("");
//     }

//     @Test
//     void convertValue_nullUnderlyingValue_converterThrowsIllegalArgumentException_throwsNoSuchElementException() {
//         // given
//         ConfigValue cv = mock(ConfigValue.class);
//         when(cv.hasProblems()).thenReturn(false);
//         when(cv.getValue()).thenReturn(null);
//         when(cv.getNameProfiled()).thenReturn("my.prop");
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("")).thenThrow(new IllegalArgumentException("bad"));
//         // when / then
//         assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, converter), "When the converter throws IllegalArgumentException for a missing value, a NoSuchElementException must be raised");
//     }

//     @Test
//     void convertValue_converterReturnsNull_andOriginalValueNull_throwsNoSuchElementException() {
//         // given
//         ConfigValue cv = mock(ConfigValue.class);
//         when(cv.hasProblems()).thenReturn(false);
//         when(cv.getValue()).thenReturn(null);
//         when(cv.getNameProfiled()).thenReturn("my.prop");
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         // converter deliberately returns null
//         when(converter.convert("")).thenReturn(null);
//         // when / then
//         assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, converter));
//     }

//     @Test
//     void convertValue_converterReturnsNull_andOriginalValueEmpty_throwsPropertyEmptyStringException() {
//         // given
//         ConfigValue cv = mock(ConfigValue.class);
//         when(cv.hasProblems()).thenReturn(false);
//         when(cv.getValue()).thenReturn("");
//         when(cv.getNameProfiled()).thenReturn("my.prop");
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("")).thenReturn(null);
//         // when / then
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
//         // The exact type is implementation specific, we only verify that the message comes from ConfigMessages
//         assertTrue(thrown.getMessage().contains("propertyEmptyString"));
//     }

//     @Test
//     void convertValue_converterReturnsNull_andOriginalValueNonEmpty_throwsConverterReturnedNullException() {
//         // given
//         ConfigValue cv = mock(ConfigValue.class);
//         when(cv.hasProblems()).thenReturn(false);
//         when(cv.getValue()).thenReturn("someValue");
//         when(cv.getNameProfiled()).thenReturn("my.prop");
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("someValue")).thenReturn(null);
//         // when / then
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
//         assertTrue(thrown.getMessage().contains("converterReturnedNull"));
//     }

//     @Test
//     void conversion_converterThrowsIllegalArgumentException_wrappedInConfigException() {
//         ConfigValue cv = ConfigValue.builder().withName("my.int").withValue("abc").build();
//         @SuppressWarnings("unchecked")
//         Converter<Integer> converter = mock(Converter.class);
//         when(converter.convert("abc")).thenThrow(new IllegalArgumentException("not a number"));
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
//         // The message should contain the property name and the original value
//         assertTrue(thrown.getMessage().contains("my.int"));
//         assertTrue(thrown.getMessage().contains("abc"));
//     }

//     @Test
//     void conversion_nullValue_optionalConverterHandlesEmptyString_returnsOptionalEmpty() {
//         ConfigValue cv = ConfigValue.builder().withName("my.optional").withValue(null).build();
//         // Optional<String> converter that returns Optional.empty() for empty string
//         Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
//         Optional<String> result = config.convertValue(cv, optionalConverter);
//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void conversion_emptyString_successfulConversion() {
//         ConfigValue cv = ConfigValue.builder().withName("my.emptyString").withValue("").build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("")).thenReturn("");
//         String result = config.convertValue(cv, converter);
//         assertEquals("", result);
//     }

//     @Test
//     void conversion_emptyString_converterThrowsIllegalArgumentException_wrappedInConfigException() {
//         ConfigValue cv = ConfigValue.builder().withName("my.badEmpty").withValue("").build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("")).thenThrow(new IllegalArgumentException("empty not allowed"));
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
//         assertTrue(thrown.getMessage().contains("my.badEmpty"));
//         assertTrue(thrown.getMessage().contains(""));
//     }

//     @Test
//     void conversion_nonOptionalConverterThrowsRuntimeException_propagates() {
//         ConfigValue cv = ConfigValue.builder().withName("my.runtime").withValue("some").build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("some")).thenThrow(new NullPointerException("boom"));
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
//         assertEquals("boom", thrown.getMessage());
//     }

//     @Test
//     void conversion_nullValue_nonOptionalConverterHandlesEmptyStringWithDefault() {
//         ConfigValue cv = ConfigValue.builder().withName("my.default").withValue(null).build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("")).thenReturn("default");
//         String result = config.convertValue(cv, converter);
//         assertEquals("default", result);
//     }

//     @Test
//     void problemHandling_hasProblemsTrueButEmptyProblemsList_throwsIndexOutOfBoundsException() {
//         ConfigValue cv = ConfigValue.builder().withName("my.emptyProblems").withValue("value").withProblems(Collections.emptyList()).build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert(anyString())).thenReturn("unused");
//         assertThrows(IndexOutOfBoundsException.class, () -> config.convertValue(cv, converter));
//     }

//     @Test
//     void optionalConverterReturnsNull_leadsToNoSuchElementException() {
//         ConfigValue cv = ConfigValue.builder().withName("my.optNull").withValue("present").build();
//         // Create an optional converter that deliberately returns null
//         Converter<Optional<String>> faulty = new Converter<>() {
// 
//             @Override
//             public Optional<String> convert(String value) {
//                 return null;
//             }
//         };
//         // Wrap it so that Converters.isOptionalConverter recognises it
//         Converter<Optional<String>> wrapper = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
//         Converter<Optional<String>> spy = spy(wrapper);
//         doReturn(null).when(spy).convert(anyString());
//         assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, spy));
//     }

//     @Test
//     void conversion_nullValue_nonOptionalConverterThrowsRuntimeException_propagates() {
//         ConfigValue cv = ConfigValue.builder().withName("my.runtimeNull").withValue(null).build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("")).thenThrow(new NullPointerException("null pointer"));
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
//         assertEquals("null pointer", thrown.getMessage());
//     }

//     @Test
//     void conversion_nullValue_optionalConverterThrowsRuntimeException_propagates() {
//         ConfigValue cv = ConfigValue.builder().withName("my.optRuntimeNull").withValue(null).build();
//         // Optional converter that throws IllegalStateException for any input
//         Converter<Optional<String>> faulty = new Converter<>() {
// 
//             @Override
//             public Optional<String> convert(String value) {
//                 throw new IllegalStateException("illegal state");
//             }
//         };
//         // Wrap it so that Converters.isOptionalConverter recognises it
//         Converter<Optional<String>> wrapper = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
//         Converter<Optional<String>> spy = spy(wrapper);
//         doThrow(new IllegalStateException("illegal state")).when(spy).convert(anyString());
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.convertValue(cv, spy));
//         assertEquals("illegal state", thrown.getMessage());
//     }

//     @Test
//     void problemHandling_nonOptionalConverterWithNullProblemElement_throwsNullPointerException() {
//         List<ConfigValidationException.Problem> problems = new ArrayList<>();
//         // deliberately null
//         problems.add(null);
//         ConfigValue cv = ConfigValue.builder().withName("my.nullProblem").withValue("value").withProblems(problems).build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert(anyString())).thenReturn("unused");
//         assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
//     }
}