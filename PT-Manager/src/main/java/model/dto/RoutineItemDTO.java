package model.dto;

import java.util.Arrays;
import java.util.List;

public class RoutineItemDTO {
    private Integer routineItemId = null;
    private int exerciseId = 0;
    private int sequence = 0;
    private String exerciseName = null;  
    private String bodyPartNames = null;
    
    public RoutineItemDTO() {
        super();
        // TODO Auto-generated constructor stub
    }
    public RoutineItemDTO(String eName) {
        super();
        this.exerciseName = eName;
    }
    public RoutineItemDTO(int routineItemId, String eName, String bNames) {
        super();
        this.routineItemId = routineItemId;
        this.exerciseName = eName;
        this.bodyPartNames = bNames;
    }
    public Integer getRoutineItemId() {
        return routineItemId;
    }
    public void setRoutineItemId(Integer routineItemId) {
        this.routineItemId = routineItemId;
    }
    
    public int getExerciseId() {
        return exerciseId;
    }
    public void setExerciseId(int exerciseId) {
        this.exerciseId = exerciseId;
    }
    public int getSequence() {
        return sequence;
    }
    public void setSequence(int sequence) {
        this.sequence = sequence;
    }
    public String getExerciseName() {
        return exerciseName;
    }
    public void setExerciseName(String eName) {
        this.exerciseName = eName;
    }
    public String getBodyPartNames() {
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
    @Override
    public String toString() {
        return "RoutineItemDTO [eName=" + exerciseName + ", bNames=" + bodyPartNames + "]";
    }
}