package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_negative_Test {

    private List<ConfigSourceWithPriority> configSourcesWithPriorities;

//     private MockedStatic<ConfigValueConfigSourceWrapper> wrapperMock;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a list containing both a positive‑priority and a negative‑priority source
        configSourcesWithPriorities = new ArrayList<>();
        ConfigSource mockConfigSource = mock(ConfigSource.class);
        ConfigSourceWithPriority positive = mock(ConfigSourceWithPriority.class);
        // positive priority
        when(positive.priority()).thenReturn(10);
        when(positive.getSource()).thenReturn(mockConfigSource);
        configSourcesWithPriorities.add(positive);
        ConfigSourceWithPriority negative = mock(ConfigSourceWithPriority.class);
        // negative priority
        when(negative.priority()).thenReturn(-5);
        when(negative.getSource()).thenReturn(mockConfigSource);
        configSourcesWithPriorities.add(negative);
    }

    @Test
    void testNegativeFlagTrue() {
        SmallRyeConfigSources sut = new SmallRyeConfigSources(configSourcesWithPriorities, true);
        assertTrue(sut.negative(), "negative() should return true when constructed with negative = true");
    }

    @Test
    void testNegativeFlagFalse() {
        SmallRyeConfigSources sut = new SmallRyeConfigSources(configSourcesWithPriorities, false);
        assertFalse(sut.negative(), "negative() should return false when constructed with negative = false");
    }
}