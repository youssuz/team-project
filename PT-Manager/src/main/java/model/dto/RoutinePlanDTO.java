package model.dto;

import java.util.Arrays;
import java.util.List;

public class RoutinePlanDTO {
    private int routineItemId = 0;
    private String exerciseName = null;   
    private String bodyPartNames = null;
    private Double targetWeight;
    private int targetReps = 0;
    private int targetSets= 0;
    
    public RoutinePlanDTO() {
        super();
        // TODO Auto-generated constructor stub
    }

    public RoutinePlanDTO(String exerciseName, Double targetWeight, int targetReps,
            int targetSets) {
        super();
        this.exerciseName = exerciseName;
        this.targetWeight = targetWeight;
        this.targetReps = targetReps;
        this.targetSets = targetSets;
    }

    public RoutinePlanDTO(int routineItemId, Double targetWeight, int targetReps, int targetSets) {
        super();
        this.routineItemId = routineItemId;
        this.targetWeight = targetWeight;
        this.targetReps = targetReps;
        this.targetSets = targetSets;
    }

    public int getRoutineItemId() {
        return routineItemId;
    }

    public void setRoutineItemId(int routineItemId) {
        this.routineItemId = routineItemId;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }
    
    public String getbNames() {
        return bodyPartNames;
    }

    public void setBodyPartNames(String bodyPartNames) {
        this.bodyPartNames = bodyPartNames;
    }

    public List<String> getBodyPartList() {
        if (bodyPartNames == null || bodyPartNames.isBlank()) {
            return List.of();
        }
        return Arrays.stream(bodyPartNames.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
    }

    public Double getTargetWeight() {
        return targetWeight;
    }

    public void setTargetWeight(Double targetWeight) {
        this.targetWeight = targetWeight;
    }

    public int getTargetReps() {
        return targetReps;
    }

    public void setTargetReps(int targetReps) {
        this.targetReps = targetReps;
    }

    public int getTargetSets() {
        return targetSets;
    }

    public void setTargetSets(int targetSets) {
        this.targetSets = targetSets;
    }

    @Override
    public String toString() {
        return "RoutinePlanDTO [exerciseName=" + exerciseName + ", bodyPartNames=" + bodyPartNames + ", targetWeight="
                + targetWeight + ", targetReps=" + targetReps + ", targetSets=" + targetSets + "]";
    }
	
}