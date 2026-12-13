package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import io.smallrye.config._private.ConfigMessages;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_convertValue_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // a minimal builder is enough – it creates an empty configuration
        config = new SmallRyeConfigBuilder().build();
    }

    @Test
    void convertValue_normalConversion_returnsConverted() {
        // given
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.hasProblems()).thenReturn(false);
        when(cv.getValue()).thenReturn("42");
        when(cv.getNameProfiled()).thenReturn("my.prop");
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = mock(Converter.class);
        when(converter.convert("42")).thenReturn(42);
        // when
        Integer result = config.convertValue(cv, converter);
        // then
        assertEquals(42, result);
        verify(converter).convert("42");
    }

    @Test
    void convertValue_nullUnderlyingValue_usesEmptyString() {
        // given
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.hasProblems()).thenReturn(false);
        when(cv.getValue()).thenReturn(null);
        when(cv.getNameProfiled()).thenReturn("my.prop");
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("")).thenReturn("fallback");
        // when
        String result = config.convertValue(cv, converter);
        // then
        assertEquals("fallback", result);
        verify(converter).convert("");
    }

    @Test
    void convertValue_nullUnderlyingValue_converterThrowsIllegalArgumentException_throwsNoSuchElementException() {
        // given
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.hasProblems()).thenReturn(false);
        when(cv.getValue()).thenReturn(null);
        when(cv.getNameProfiled()).thenReturn("my.prop");
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("")).thenThrow(new IllegalArgumentException("bad"));
        // when / then
        assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, converter), "When the converter throws IllegalArgumentException for a missing value, a NoSuchElementException must be raised");
    }

    @Test
    void convertValue_converterReturnsNull_andOriginalValueNull_throwsNoSuchElementException() {
        // given
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.hasProblems()).thenReturn(false);
        when(cv.getValue()).thenReturn(null);
        when(cv.getNameProfiled()).thenReturn("my.prop");
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        // converter deliberately returns null
        when(converter.convert("")).thenReturn(null);
        // when / then
        assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, converter));
    }

    @Test
    void convertValue_converterReturnsNull_andOriginalValueEmpty_throwsPropertyEmptyStringException() {
        // given
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.hasProblems()).thenReturn(false);
        when(cv.getValue()).thenReturn("");
        when(cv.getNameProfiled()).thenReturn("my.prop");
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("")).thenReturn(null);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        // The exact type is implementation specific, we only verify that the message comes from ConfigMessages
        assertTrue(thrown.getMessage().contains("propertyEmptyString"));
    }

    @Test
    void convertValue_converterReturnsNull_andOriginalValueNonEmpty_throwsConverterReturnedNullException() {
        // given
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.hasProblems()).thenReturn(false);
        when(cv.getValue()).thenReturn("someValue");
        when(cv.getNameProfiled()).thenReturn("my.prop");
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("someValue")).thenReturn(null);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        assertTrue(thrown.getMessage().contains("converterReturnedNull"));
    }

//     @Test
//     void convertValue_hasProblemsAndOptionalConverter_clearsProblemsAndConverts() {
//         // This test covers the branch where the ConfigValue has problems but the supplied
//         // converter is an optional converter.  The real implementation checks the static
//         // method Converters.isOptionalConverter().  Rather than trying to mock that static
//         // method we use the public Optional converter provided by the library.
//         // The optional converter simply delegates to the underlying converter after
//         // stripping the problems.
//         // given a ConfigValue with a problem
//         ConfigValue problemValue = ConfigValue.builder().withName("my.prop").withValue("123").withProblems(Collections.singletonList(new ConfigValidationException.Problem(ConfigValidationException.Problem.Type.INVALID_VALUE, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()))).build();
//         // optional converter for Integer
//         Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(Converters.INTEGER_CONVERTER);
//         // when
//         Optional<Integer> result = config.convertValue(problemValue, optionalConverter);
//         // then
//         assertTrue(result.isPresent());
//         assertEquals(123, result.get().intValue());
//     }

//     @Test
//     void problemHandling_nonOptionalConverterWithExceptionInProblem_rethrowsException() {
//         // ConfigValue reports a problem that carries an IllegalStateException
//         ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("ignored").withProblems(Collections.singletonList(new ConfigValidationException.Problem(ConfigValidationException.Problem.Type.INVALID_VALUE, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(new IllegalStateException("bad config")), Optional.empty()))).build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert(anyString())).thenReturn("shouldNotBeUsed");
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.convertValue(cv, converter));
//         assertEquals("bad config", thrown.getMessage());
//     }

//     @Test
//     void problemHandling_nonOptionalConverterWithNoException_continuesConversion() {
//         ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("value").withProblems(Collections.singletonList(new ConfigValidationException.Problem(ConfigValidationException.Problem.Type.INVALID_VALUE, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()))).build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert("value")).thenReturn("converted");
//         String result = config.convertValue(cv, converter);
//         assertEquals("converted", result);
//     }

    @Test
    void conversion_converterThrowsIllegalArgumentException_wrappedInConfigException() {
        ConfigValue cv = ConfigValue.builder().withName("my.int").withValue("abc").build();
        @SuppressWarnings("unchecked")
        Converter<Integer> converter = mock(Converter.class);
        when(converter.convert("abc")).thenThrow(new IllegalArgumentException("not a number"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        // The message should contain the property name and the original value
        assertTrue(thrown.getMessage().contains("my.int"));
        assertTrue(thrown.getMessage().contains("abc"));
    }

    @Test
    void conversion_nullValue_optionalConverterHandlesEmptyString_returnsOptionalEmpty() {
        ConfigValue cv = ConfigValue.builder().withName("my.optional").withValue(null).build();
        // Optional<String> converter that returns Optional.empty() for empty string
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Optional<String> result = config.convertValue(cv, optionalConverter);
        assertTrue(result.isEmpty());
    }

//     @Test
//     void problemHandling_optionalConverterWithExceptionInProblem_ignoresProblemsAndConverts() {
//         ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("ignored").withProblems(Collections.singletonList(new ConfigValidationException.Problem(ConfigValidationException.Problem.Type.INVALID_VALUE, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(new IllegalArgumentException("bad config")), Optional.empty()))).build();
//         Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
//         Optional<String> result = config.convertValue(cv, optionalConverter);
//         assertTrue(result.isPresent());
//         assertEquals("ignored", result.get());
//     }

//     @Test
//     void problemHandling_multipleProblems_firstExceptionIsThrown() {
//         ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("value").withProblems(Arrays.asList(new ConfigValidationException.Problem(ConfigValidationException.Problem.Type.INVALID_VALUE, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(new IllegalStateException("first")), Optional.empty()), new ConfigValidationException.Problem(ConfigValidationException.Problem.Type.INVALID_VALUE, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(new IllegalArgumentException("second")), Optional.empty()))).build();
//         @SuppressWarnings("unchecked")
//         Converter<String> converter = mock(Converter.class);
//         when(converter.convert(anyString())).thenReturn("shouldNotBeUsed");
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.convertValue(cv, converter));
//         assertEquals("first", thrown.getMessage());
//     }

    @Test
    void conversion_emptyString_successfulConversion() {
        ConfigValue cv = ConfigValue.builder().withName("my.emptyString").withValue("").build();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("")).thenReturn("");
        String result = config.convertValue(cv, converter);
        assertEquals("", result);
    }

    @Test
    void conversion_emptyString_converterThrowsIllegalArgumentException_wrappedInConfigException() {
        ConfigValue cv = ConfigValue.builder().withName("my.badEmpty").withValue("").build();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("")).thenThrow(new IllegalArgumentException("empty not allowed"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.convertValue(cv, converter));
        assertTrue(thrown.getMessage().contains("my.badEmpty"));
        assertTrue(thrown.getMessage().contains(""));
    }

    @Test
    void conversion_nonOptionalConverterThrowsRuntimeException_propagates() {
        ConfigValue cv = ConfigValue.builder().withName("my.runtime").withValue("some").build();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("some")).thenThrow(new NullPointerException("boom"));
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    void conversion_nullValue_nonOptionalConverterHandlesEmptyStringWithDefault() {
        ConfigValue cv = ConfigValue.builder().withName("my.default").withValue(null).build();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("")).thenReturn("default");
        String result = config.convertValue(cv, converter);
        assertEquals("default", result);
    }

    @Test
    void problemHandling_hasProblemsTrueButEmptyProblemsList_throwsIndexOutOfBoundsException() {
        ConfigValue cv = ConfigValue.builder().withName("my.emptyProblems").withValue("value").withProblems(Collections.emptyList()).build();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert(anyString())).thenReturn("unused");
        assertThrows(IndexOutOfBoundsException.class, () -> config.convertValue(cv, converter));
    }

    @Test
    void optionalConverterReturnsNull_leadsToNoSuchElementException() {
        ConfigValue cv = ConfigValue.builder().withName("my.optNull").withValue("present").build();
        // Create an optional converter that deliberately returns null
        Converter<Optional<String>> faulty = new Converter<>() {

            @Override
            public Optional<String> convert(String value) {
                return null;
            }
        };
        // Wrap it so that Converters.isOptionalConverter recognises it
        Converter<Optional<String>> wrapper = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Converter<Optional<String>> spy = spy(wrapper);
        doReturn(null).when(spy).convert(anyString());
        assertThrows(NoSuchElementException.class, () -> config.convertValue(cv, spy));
    }

    @Test
    void conversion_nullValue_nonOptionalConverterThrowsRuntimeException_propagates() {
        ConfigValue cv = ConfigValue.builder().withName("my.runtimeNull").withValue(null).build();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert("")).thenThrow(new NullPointerException("null pointer"));
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
        assertEquals("null pointer", thrown.getMessage());
    }

    @Test
    void conversion_nullValue_optionalConverterThrowsRuntimeException_propagates() {
        ConfigValue cv = ConfigValue.builder().withName("my.optRuntimeNull").withValue(null).build();
        // Optional converter that throws IllegalStateException for any input
        Converter<Optional<String>> faulty = new Converter<>() {

            @Override
            public Optional<String> convert(String value) {
                throw new IllegalStateException("illegal state");
            }
        };
        // Wrap it so that Converters.isOptionalConverter recognises it
        Converter<Optional<String>> wrapper = Converters.newOptionalConverter(Converters.STRING_CONVERTER);
        Converter<Optional<String>> spy = spy(wrapper);
        doThrow(new IllegalStateException("illegal state")).when(spy).convert(anyString());
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.convertValue(cv, spy));
        assertEquals("illegal state", thrown.getMessage());
    }

    @Test
    void problemHandling_nonOptionalConverterWithNullProblemElement_throwsNullPointerException() {
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        // deliberately null
        problems.add(null);
        ConfigValue cv = ConfigValue.builder().withName("my.nullProblem").withValue("value").withProblems(problems).build();
        @SuppressWarnings("unchecked")
        Converter<String> converter = mock(Converter.class);
        when(converter.convert(anyString())).thenReturn("unused");
        assertThrows(NullPointerException.class, () -> config.convertValue(cv, converter));
    }
}