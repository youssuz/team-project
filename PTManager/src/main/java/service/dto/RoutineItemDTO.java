package service.dto;

import java.util.List;

public class RoutineItemDTO {
    private String eName = null;  
    private String bNames = null;
    private List<String> bodyPartList;
    
    public RoutineItemDTO() {
        super();
        // TODO Auto-generated constructor stub
    }
    public RoutineItemDTO(String eName) {
        super();
        this.eName = eName;
    }
    public RoutineItemDTO(String eName, List<String> bodyPartList) {
        super();
        this.eName = eName;
        this.bodyPartList = bodyPartList;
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
    public void setBodyPartList(List<String> bodyPartList) {
        this.bodyPartList = bodyPartList;
    }
    @Override
    public String toString() {
        return "RoutineItemDTO [eName=" + eName + ", bNames=" + bodyPartList + "]";
    }
}
