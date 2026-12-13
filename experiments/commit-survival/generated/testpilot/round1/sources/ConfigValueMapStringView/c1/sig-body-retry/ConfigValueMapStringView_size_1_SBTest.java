package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#size()}.
 */
public class ConfigValueMapStringView_size_1_SBTest {

    @Test
    public void testSize() {
        // Arrange: create a mock delegate map and define its size()
        @SuppressWarnings("unchecked")
        Map<String, String> delegate = Mockito.mock(Map.class);
        Mockito.when(delegate.size()).thenReturn(7);

        // The constructor of ConfigValueMapStringView expects:
        //   (Map<String,String> delegate, String prefix, int offset)
        // Use an empty prefix and zero offset so the view reflects the delegate directly.
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate, "", 0);

        // Act: invoke size()
        int result = view.size();

        // Assert: the result matches the delegate's size and the delegate method was called
        assertEquals("size() should return the delegate's size", 7, result);
        Mockito.verify(delegate, Mockito.times(1)).size();

        // Additionally, demonstrate Hamcrest usage (optional but allowed)
        assertThat(result, is(7));
    }
}
