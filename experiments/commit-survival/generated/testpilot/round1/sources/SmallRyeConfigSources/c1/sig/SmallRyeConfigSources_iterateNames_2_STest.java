package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.mockito.Mockito.*;

public class SmallRyeConfigSources_iterateNames_2_STest {

    @Test
    public void testIterateNames() {
        // Arrange – create two mock ConfigSource objects with distinct names
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        when(sourceA.getName()).thenReturn("alpha-source");
        when(sourceB.getName()).thenReturn("beta-source");

        // Mock the ConfigSourceInterceptorContext to return the above sources in a defined order
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        when(context.getConfigSources()).thenReturn(Arrays.asList(sourceA, sourceB));

        // Act – invoke the method under test
        Iterator<String> nameIterator = SmallRyeConfigSources.iterateNames(context);

        // Assert – collect iterator contents and verify order and content
        assertNotNull("Iterator must not be null", nameIterator);
        List<String> names = Arrays.asList(nameIterator.next(), nameIterator.next());

        // The iterator should have exactly the two names in the order supplied by the context
        assertThat(names, contains("alpha-source", "beta-source"));

        // The iterator should now be exhausted
        assertFalse("Iterator should be exhausted after two elements", nameIterator.hasNext());

        // Verify that the context and config sources were interacted with as expected
        verify(context, times(1)).getConfigSources();
        verify(sourceA, times(1)).getName();
        verify(sourceB, times(1)).getName();
        verifyNoMoreInteractions(context, sourceA, sourceB);
    }
}
