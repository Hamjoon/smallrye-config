package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class Converters_newOptionalConverter_7_SDTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- Arrange -----
        // Create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // Define behavior: "foo" -> "value", "bar" -> null
        Mockito.when(delegate.convert("foo")).thenReturn("value");
        Mockito.when(delegate.convert("bar")).thenReturn(null);

        // ----- Act -----
        // Obtain the optional‑wrapping converter
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);

        // ----- Assert -----
        // 1. Non‑null conversion should be wrapped in Optional.of(...)
        Optional<String> resultFoo = optionalConverter.convert("foo");
        assertNotNull("Result for 'foo' must not be null", resultFoo);
        assertTrue("Result for 'foo' must be present", resultFoo.isPresent());
        assertThat(resultFoo.get(), is("value"));

        // 2. Null conversion should become Optional.empty()
        Optional<String> resultBar = optionalConverter.convert("bar");
        assertNotNull("Result for 'bar' must not be null", resultBar);
        assertFalse("Result for 'bar' must be empty", resultBar.isPresent());

        // Verify that the delegate was invoked exactly once per input
        Mockito.verify(delegate, Mockito.times(1)).convert("foo");
        Mockito.verify(delegate, Mockito.times(1)).convert("bar");

        // 3. Passing a null delegate to newOptionalConverter must throw NPE
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
