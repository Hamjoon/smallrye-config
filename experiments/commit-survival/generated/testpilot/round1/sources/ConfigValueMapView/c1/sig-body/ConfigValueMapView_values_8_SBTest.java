package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Iterator;

import static org.junit.Assert.*;

public class ConfigValueMapView_values_8_SBTest {

    @Test
    public void testValues() {
        // Prepare a deterministic delegate map (LinkedHashMap preserves insertion order)
        Map<String, ConfigValue> delegate = new LinkedHashMap<>();

        // Mock ConfigValue instances
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv1.getValue()).thenReturn("value1");
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv2.getValue()).thenReturn(null); // test null handling
        ConfigValue cv3 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv3.getValue()).thenReturn("value3");

        // Populate the delegate map
        delegate.put("key1", cv1);
        delegate.put("key2", cv2);
        delegate.put("key3", cv3);

        // Create the view under test
        ConfigValueMapView view = new ConfigValueMapView(delegate);

        // First call to values() should create the collection
        Collection<String> values1 = view.values();
        assertNotNull("values() should not return null", values1);
        assertEquals("Collection size should match delegate size", delegate.size(), values1.size());

        // Collect the values via iterator to verify order and content
        List<String> iterated = new ArrayList<>();
        for (String v : values1) {
            iterated.add(v);
        }
        List<String> expected = new ArrayList<>();
        expected.add("value1");
        expected.add(null);
        expected.add("value3");
        assertEquals("Iterated values should match expected order and content", expected, iterated);

        // Second call to values() should return the same cached collection instance
        Collection<String> values2 = view.values();
        assertSame("Subsequent calls to values() should return the same instance", values1, values2);

        // Verify that the collection reflects changes in the underlying delegate after creation
        ConfigValue cv4 = Mockito.mock(ConfigValue.class);
        Mockito.when(cv4.getValue()).thenReturn("value4");
        delegate.put("key4", cv4);
        // The cached collection should reflect the new entry because it delegates size() and iterator() to the map
        assertEquals("Collection size should reflect updated delegate size", 4, values1.size());
        Iterator<String> it = values1.iterator();
        List<String> afterUpdate = new ArrayList<>();
        while (it.hasNext()) {
            afterUpdate.add(it.next());
        }
        List<String> expectedAfterUpdate = new ArrayList<>(expected);
        expectedAfterUpdate.add("value4");
        assertEquals("Iterated values after delegate update should include new entry", expectedAfterUpdate, afterUpdate);
    }
}
