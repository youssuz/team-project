package model.dto;

import java.util.Arrays;
import java.util.List;

public class ExerciseDTO {
	private int exerciseId = 0;
	private String exerciseName = null;
	private String bodyPartNames = null; // LISTAGG ,로 구분한 bodyPart 이름들
	private String description = null;

	
	public ExerciseDTO(int exerciseId, String exerciseName, String bodyPartNames, String description) {
        super();
        this.exerciseId = exerciseId;
        this.exerciseName = exerciseName;
        this.bodyPartNames = bodyPartNames;
        this.description = description;
    }

    public int getExerciseId() {
		return exerciseId;
	}

	public void setExerciseId(int exerciseId) {
		this.exerciseId = exerciseId;
	}

	public String getExerciseName() { 
		return exerciseName;
	}

	public void setExerciseName(String exerciseName) {
		this.exerciseName = exerciseName;
	}

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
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
}
