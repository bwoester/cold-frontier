package de.bwoester.coldfrontier.progress;

import de.bwoester.coldfrontier.time.GameTime;
import de.bwoester.coldfrontier.TestValues;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingDataProvider;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.data.Keys;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    @Mock
    private BuildingDataProvider buildingDataProvider;
    
    @Mock
    private Building building;
    
    @Mock
    private BuildingMsg buildingMsg;

    private TestValues testValues;
    private Value<ProgressMsg> progress;
    private ProgressService progressService;
    
    @BeforeEach
    void setUp() {
        testValues = new TestValues();
        progress = testValues.util
                .get(ProgressMsg.class, Keys.Progress.building("planet-1"));
        progressService = new ProgressService(progress, buildingDataProvider);
    }

    @AfterEach
    void tearDown() {
        log.info("event log:\n{}", testValues.util.prettyPrint());
    }
    
    @Test
    void startBuilding_ShouldAddProgressMessage() {
        // When
        progressService.startBuilding(building, 1.0);
        
        // Then
        ProgressMsg latest = progress.get();
        assertNotNull(latest);
        assertInstanceOf(CreateBuildingProgressMsg.class, latest);
        
        CreateBuildingProgressMsg msg = (CreateBuildingProgressMsg) latest;
        assertSame(building, msg.building());
        assertEquals(1.0, msg.timeToBuildMultiplier());
        assertEquals(0.0, msg.progress());
        assertFalse(msg.consumed());
    }
    
    @Test
    void hasBuildingInProgress_WithNoBuilding_ShouldReturnFalse() {
        // When & Then
        assertFalse(progressService.hasBuildingInProgress());
    }
    
    @Test
    void hasBuildingInProgress_WithBuildingInProgress_ShouldReturnTrue() {
        // Given
        progressService.startBuilding(building, 1.0);
        
        // When & Then
        assertTrue(progressService.hasBuildingInProgress());
    }
    
    @Test
    void hasBuildingInProgress_WithCompletedBuilding_ShouldReturnFalse() {
        // Given
        progress.set(new CreateBuildingProgressMsg(building, 1.0, GameTime.ONE, false));
        
        // When & Then
        assertFalse(progressService.hasBuildingInProgress());
    }
    
    @Test
    void advanceConstruction_WithNoBuilding_ShouldDoNothing() {
        // When
        progressService.advanceConstruction(GameTime.of(Duration.ofSeconds(1)));
        
        // Then
        assertFalse(progress.isPresent());
    }
    
    @Test
    void advanceConstruction_WithBuildingInProgress_ShouldIncrementProgress() {
        // Given
        progressService.startBuilding(building, 1.0);
        
        // When
        when(buildingDataProvider.getData(building)).thenReturn(buildingMsg);
        when(buildingMsg.buildTimeSeconds()).thenReturn(10L);
        progressService.advanceConstruction(GameTime.of(Duration.ofSeconds(1)));
        
        // Then
        ProgressMsg latest = progress.get();
        assertEquals(0.1, latest.progress()); // Exact 1/10 progress increment
    }
    
    @Test
    void advanceConstruction_WithTimeToBuildMultiplier_ShouldAdjustIncrement() {
        // Given
        progressService.startBuilding(building, 2.0); // Double the build time
        
        // When
        when(buildingDataProvider.getData(building)).thenReturn(buildingMsg);
        when(buildingMsg.buildTimeSeconds()).thenReturn(10L);
        progressService.advanceConstruction(GameTime.of(Duration.ofSeconds(1)));
        
        // Then
        ProgressMsg latest = progress.get();
        assertEquals(0.05, latest.progress()); // Exact 1/20 progress increment
    }
    
    @Test
    void advanceConstruction_WithCompletedButNotConsumedBuilding_ShouldKeepCompletedProgress() {
        when(buildingDataProvider.getData(building)).thenReturn(buildingMsg);
        when(buildingMsg.buildTimeSeconds()).thenReturn(10L);
        // Given
        CreateBuildingProgressMsg msg = new CreateBuildingProgressMsg(building, 1.0, GameTime.ONE, false);
        progress.set(msg);

        // TODO register a watcher and verify no new messages are added?

        // When
        progressService.advanceConstruction(GameTime.of(Duration.ofSeconds(1)));
        
        // Then
        assertEquals(msg, progress.get());
    }
    
    @Test
    void advanceConstruction_WithCompletedAndConsumedBuilding_ShouldDoNothing() {
        // Given
        CreateBuildingProgressMsg msg = new CreateBuildingProgressMsg(building, 1.0, GameTime.ONE, true);
        progress.set(msg);

        // When
        progressService.advanceConstruction(GameTime.of(Duration.ofSeconds(1)));
        
        // Then
        assertEquals(msg, progress.get());
    }
    
    @Test
    void pollCompletedBuilding_WithNoBuilding_ShouldReturnEmpty() {
        // When
        Optional<Building> result = progressService.pollCompletedBuilding();
        
        // Then
        assertTrue(result.isEmpty());
    }
    
    @Test
    void pollCompletedBuilding_WithIncompleteBuilding_ShouldReturnEmpty() {
        // Given
        progressService.startBuilding(building, 1.0);
        
        // When
        Optional<Building> result = progressService.pollCompletedBuilding();
        
        // Then
        assertTrue(result.isEmpty());
    }
    
    @Test
    void pollCompletedBuilding_WithCompletedBuilding_ShouldReturnAndMarkConsumed() {
        // Given
        progress.set(new CreateBuildingProgressMsg(building, 1.0, GameTime.ONE, false));
        
        // When
        Optional<Building> result = progressService.pollCompletedBuilding();
        
        // Then
        assertTrue(result.isPresent());
        assertSame(building, result.get());
        
        // The building should be marked as consumed
        ProgressMsg latest = progress.get();
        assertTrue(latest.consumed());
    }
    
    @Test
    void pollCompletedBuilding_WithAlreadyConsumedBuilding_ShouldReturnEmpty() {
        // Given
        progress.set(new CreateBuildingProgressMsg(building, 1.0, GameTime.ONE, true));
        
        // When
        Optional<Building> result = progressService.pollCompletedBuilding();
        
        // Then
        assertTrue(result.isEmpty());
    }
    
    @Test
    void completeScenario_StartBuildAndCompleteBuilding() {
        // Given
        progressService.startBuilding(building, 1.0);
        
        // Advance through nine seconds of construction.
        when(buildingDataProvider.getData(building)).thenReturn(buildingMsg);
        when(buildingMsg.buildTimeSeconds()).thenReturn(10L);
        progressService.advanceConstruction(GameTime.of(Duration.ofSeconds(9)));
        
        // Verify progress at 90%
        assertEquals(0.9, progress.get().progress());
        assertTrue(progressService.hasBuildingInProgress());
        
        // Advance to the exact completion time
        progressService.advanceConstruction(GameTime.of(Duration.ofSeconds(1)));
        
        // Verify building is complete but not consumed
        assertEquals(1.0, progress.get().progress());
        assertFalse(progressService.hasBuildingInProgress());
        assertFalse(progress.get().consumed());
        
        // Poll the completed building
        Optional<Building> completed = progressService.pollCompletedBuilding();
        
        // Verify building is returned and marked as consumed
        assertTrue(completed.isPresent());
        assertSame(building, completed.get());
        assertTrue(progress.get().consumed());
        
        // Further polls should return empty
        assertTrue(progressService.pollCompletedBuilding().isEmpty());
    }

}
