package model.dto;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/*
 * 추천 후보 운동 (R35)
* - 운동 1개 + 점수 계산용 값 (마지막 수행일, 누적 횟수, 복합 여부, 트레이너 지도 여부)
* - lastDate가 null / doneCount가 0이면 처음 해보는 운동
*/

public class ExerciseCandidateDTO {
	private int exerciseId = 0;
	private String eName = null;
	private int bodyPartId = 0;
	private String bName = null;
	private Date lastDate = null;
	private int targetCount = 1;	// ExerciseTarget 행 수 (2 이상이면 복합운동)
	private int doneCount = 0;		// 누적 수행 횟수 (0이면 처음 해보는 운동)
	private boolean trainerTaught = false; // PT 계획에 포함된 적 있는 운동
	private List<Integer> partIds = new ArrayList<Integer>(); // 자극 부위 id 전부
	private double score = 0; 		// 추천 점수 (화면/디버깅용)
	
	public int getTargetCount() {
		return targetCount;
	}

	public void setTargetCount(int targetCount) {
		this.targetCount = targetCount;
	}

	public int getDoneCount() {
		return doneCount;
	}

	public void setDoneCount(int doneCount) {
		this.doneCount = doneCount;
	}

	public boolean isTrainerTaught() {
		return trainerTaught;
	}

	public void setTrainerTaught(boolean trainerTaught) {
		this.trainerTaught = trainerTaught;
	}

	public List<Integer> getPartIds() {
		return partIds;
	}

	public void setPartIds(List<Integer> partIds) {
		this.partIds = partIds;
	}

	public double getScore() {
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}

	
	// Exercise domain과 통합
	private String bNames = null; // LISTAGG ,로 구분한 bodyPart 이름들
	private List<String> bodyPartList = null;
	private String description = null;
	
	public ExerciseCandidateDTO() {
	}

	public ExerciseCandidateDTO(int exerciseId, String eName, int bodyPartId, String bName, Date lastDate) {
		this.exerciseId = exerciseId;
		this.eName = eName;
		this.bodyPartId = bodyPartId;
		this.bName = bName;
		this.lastDate = lastDate;
	}
    public ExerciseCandidateDTO(int exerciseId, String eName, String description) {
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

	public String getEName() { // EL ${exercise.eName} 으로 불러오지 못함
		return eName;
	}

	public void setEName(String eName) {
		this.eName = eName;
	}

	public int getBodyPartId() {
		return bodyPartId;
	}

	public void setBodyPartId(int bodyPartId) {
		this.bodyPartId = bodyPartId;
	}

	public String getBName() {
		return bName;
	}

	public void setBName(String bName) {
		this.bName = bName;
	}

	public Date getLastDate() {
		return lastDate;
	}

	public void setLastDate(Date lastDate) {
		this.lastDate = lastDate;
	}

	public boolean isCompound() { return targetCount >= 2; }
	public boolean isNew() { return doneCount == 0; }
	
	// Exercise domain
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
		return "ExerciseCandidateDTO [exerciseId=" + exerciseId + ", eName=" + eName + ", bodyPartId=" + bodyPartId
				+ ", bName=" + bName + ", lastDate=" + lastDate + "]";
	}
}
