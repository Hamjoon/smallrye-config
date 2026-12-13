package io.smallrye.config;

import io.smallrye.config.common.ConfigValueMap;          // corrected import
import io.smallrye.config.ConfigValueMapStringView;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

public class ConfigValueMapStringView_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: mock the delegate map and define its size
        ConfigValueMap delegate = Mockito.mock(ConfigValueMap.class);
        Mockito.when(delegate.size()).thenReturn(3);

        // Act: create the view and invoke size()
        ConfigValueMapStringView view = new ConfigValueMapStringView(delegate);
        int actualSize = view.size();

        // Assert: the size should match the delegate's size
        assertEquals(3, actualSize);
        // Verify that the delegate's size() method was indeed called
        Mockito.verify(delegate).size();
    }
}
