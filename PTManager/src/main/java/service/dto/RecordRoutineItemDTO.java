package service.dto;

import java.util.ArrayList;
import java.util.List;

// 운동 기록 상세 화면 오른쪽에 띄울 루틴 운동 하나 (운동 정보 + 목표 + 실제로 한 세트)
// 세트 저장하려면 routineItemId가 필요해서 따로 만듦
public class RecordRoutineItemDTO {
	private int routineItemId;
	private int sequence;				// 루틴 안에서 순서
	private String exerciseName;		// 운동 이름
	private List<String> bodyPartList;	// 운동 부위
	private Double targetWeight;		// 목표 무게 (PT 배정 없으면 null)
	private Integer targetReps;			// 목표 횟수
	private Integer targetSets;			// 목표 세트
	private List<PerformedSetDTO> sets = new ArrayList<PerformedSetDTO>();	// 실제로 한 세트

	public RecordRoutineItemDTO() {
	}

	public int getRoutineItemId() {
		return routineItemId;
	}

	public void setRoutineItemId(int routineItemId) {
		this.routineItemId = routineItemId;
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

	public void setExerciseName(String exerciseName) {
		this.exerciseName = exerciseName;
	}

	public List<String> getBodyPartList() {
		return bodyPartList;
	}

	public void setBodyPartList(List<String> bodyPartList) {
		this.bodyPartList = bodyPartList;
	}

	public Double getTargetWeight() {
		return targetWeight;
	}

	public void setTargetWeight(Double targetWeight) {
		this.targetWeight = targetWeight;
	}

	public Integer getTargetReps() {
		return targetReps;
	}

	public void setTargetReps(Integer targetReps) {
		this.targetReps = targetReps;
	}

	public Integer getTargetSets() {
		return targetSets;
	}

	public void setTargetSets(Integer targetSets) {
		this.targetSets = targetSets;
	}

	public List<PerformedSetDTO> getSets() {
		return sets;
	}

	public void setSets(List<PerformedSetDTO> sets) {
		this.sets = sets;
	}

	// 목표 값이 하나라도 있는지 (JSP에서 ${item.hasTarget})
	public boolean isHasTarget() {
		return targetWeight != null || targetReps != null || targetSets != null;
	}

	@Override
	public String toString() {
		return "RecordRoutineItemDTO [routineItemId=" + routineItemId + ", sequence=" + sequence + ", exerciseName="
				+ exerciseName + ", bodyPartList=" + bodyPartList + ", targetWeight=" + targetWeight + ", targetReps="
				+ targetReps + ", targetSets=" + targetSets + ", sets=" + sets + "]";
	}
}
