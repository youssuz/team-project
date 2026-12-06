package model.domain;

import java.util.List;

public class Exercise {
    private int exerciseId;
    private String eName;
    private String description;
    private String bNames = null;
    private List<String> bodyPartList;
    
    public Exercise() {
        super();
        // TODO Auto-generated constructor stub
    }
    public Exercise(int exerciseId, String eName, String description) {
        super();
        this.exerciseId = exerciseId;
        this.eName = eName;
        this.description = description;
    }
    public int getExerciseId() {
        return exerciseId;
    }
    public void setExerciseId(int exerciseId) {
        this.exerciseId = exerciseId;
    }
    public String geteName() {
        return eName;
    }
    public void seteName(String eName) {
        this.eName = eName;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getbNames() {
        return bNames;
    }
    public void setbNames(String bNames) {
        this.bNames = bNames;
    }
    public List<String> getBodyPartList() {
        return bodyPartList;
    }
    public void setBodyPartList(List<String> bodyPartList) {
        this.bodyPartList = bodyPartList;
    }
    @Override
    public String toString() {
        return "Exercise [exerciseId=" + exerciseId + ", eName=" + eName + ", description=" + description + "]";
    }
}
