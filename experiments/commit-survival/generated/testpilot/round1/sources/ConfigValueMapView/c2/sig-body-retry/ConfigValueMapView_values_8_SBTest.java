package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.collection.IsIterableContainingInOrder.contains; // <-- fixed import
import org.mockito.Mockito;

import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#values()}.
 */
public class ConfigValueMapView_values_8_SBTest {

    @Test
    public void testValues() {
        // ----- arrange -------------------------------------------------------
        // Create a deterministic delegate map (LinkedHashMap preserves insertion order)
        Map<String, ConfigValue> delegate = new LinkedHashMap<>();

        // Mock ConfigValue instances
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("valA");

        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv2.getValue()).thenReturn(null);

        delegate.put("a", cv1);
        delegate.put("b", cv2);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // ----- act -----------------------------------------------------------
        Collection<String> valuesFirstCall = view.values();
        Collection<String> valuesSecondCall = view.values(); // should be cached

        // ----- assert ---------------------------------------------------------
        // The same collection instance must be returned on subsequent calls
        assertSame("values() should return a cached collection", valuesFirstCall, valuesSecondCall);

        // Size must reflect the delegate size
        assertEquals("Collection size must match delegate size", delegate.size(), valuesFirstCall.size());

        // The iterator must return the underlying ConfigValue.getValue() results in order
        Iterator<String> iterator = valuesFirstCall.iterator();

        assertTrue("Iterator should have first element", iterator.hasNext());
        assertEquals("First element should be the value of cv1", "valA", iterator.next());

        assertTrue("Iterator should have second element", iterator.hasNext());
        assertThat("Second element should be null (value of cv2)", iterator.next(), nullValue());

        assertFalse("Iterator should be exhausted", iterator.hasNext());

        // Hamcrest style check of the whole collection content and order
        assertThat("Collection content order must be preserved",
                valuesFirstCall, contains("valA", nullValue()));
    }
}
