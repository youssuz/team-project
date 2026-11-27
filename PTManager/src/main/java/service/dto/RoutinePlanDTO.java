package service.dto;

import java.util.List;

public class RoutinePlanDTO {
    private String eName = null;   
    private String bNames = null;
    private List<String> bodyPartList;
    private Double targetWeight;
    private int targetReps = 0;
    private int targetSets= 0;
    
    public RoutinePlanDTO() {
        super();
        // TODO Auto-generated constructor stub
    }

    public RoutinePlanDTO(String exerciseName, List<String> bodyPartList, Double targetWeight, int targetReps,
            int targetSets) {
        super();
        this.eName = exerciseName;
        this.bodyPartList = bodyPartList;
        this.targetWeight = targetWeight;
        this.targetReps = targetReps;
        this.targetSets = targetSets;
    }

    public String getEName() {
        return eName;
    }

    public void setEName(String eName) {
        this.eName = eName;
    }
    
    public String getBNames() {
        return bNames;
    }

    public void setBNames(String bNames) {
        this.bNames = bNames;
    }

    public List<String> getBodyPartList() {
        return bodyPartList;
    }

    public void setBodyPartList(List<String> bNames) {
        this.bodyPartList = bNames;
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
        return "RoutinePlanDTO [exerciseName=" + eName + ", bodyPartList=" + bodyPartList + ", targetWeight="
                + targetWeight + ", targetReps=" + targetReps + ", targetSets=" + targetSets + "]";
    }
	
}
