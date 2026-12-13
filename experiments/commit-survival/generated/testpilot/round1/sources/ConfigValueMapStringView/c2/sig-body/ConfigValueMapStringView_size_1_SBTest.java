package io.smallrye.config;

import io.smallrye.config.ConfigValueMapStringView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link ConfigValueMapStringView#size()}.
 */
public class ConfigValueMapStringView_size_1_SBTest {

    @Test
    public void testSize() {
        // Arrange: create a mock delegate map that returns a known size
        @SuppressWarnings("unchecked")
        Map<String, ConfigValue> mockDelegate = Mockito.mock(Map.class);
        Mockito.when(mockDelegate.size()).thenReturn(7);

        // Act: create the view and invoke size()
        ConfigValueMapStringView view = new ConfigValueMapStringView(mockDelegate);
        int actualSize = view.size();

        // Assert: the size reported by the view matches the delegate's size
        assertEquals("The size reported by ConfigValueMapStringView should match the delegate's size", 7, actualSize);
        assertThat(actualSize, Matchers.is(7));
    }
}
