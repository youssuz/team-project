package service.dto;

// PerformedSet 테이블 DTO (운동 기록에서 루틴 운동별로 실제로 한 세트 하나)
// PK가 (setIdx, exerciseRecordId, routineItemId) 세 개라서 시퀀스 안 씀
public class PerformedSetDTO {
	private int setIdx;				// 몇 번째 세트인지 (1부터)
	private long exerciseRecordId;	// 어떤 운동 기록의 세트인지
	private int routineItemId;		// 루틴 안의 어떤 운동인지
	private Double weight;			// 무게 (kg)
	private Integer reps;			// 횟수

	public PerformedSetDTO() {
	}

	public PerformedSetDTO(int setIdx, long exerciseRecordId, int routineItemId, Double weight, Integer reps) {
		this.setIdx = setIdx;
		this.exerciseRecordId = exerciseRecordId;
		this.routineItemId = routineItemId;
		this.weight = weight;
		this.reps = reps;
	}

	public int getSetIdx() {
		return setIdx;
	}

	public void setSetIdx(int setIdx) {
		this.setIdx = setIdx;
	}

	public long getExerciseRecordId() {
		return exerciseRecordId;
	}

	public void setExerciseRecordId(long exerciseRecordId) {
		this.exerciseRecordId = exerciseRecordId;
	}

	public int getRoutineItemId() {
		return routineItemId;
	}

	public void setRoutineItemId(int routineItemId) {
		this.routineItemId = routineItemId;
	}

	public Double getWeight() {
		return weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
	}

	public Integer getReps() {
		return reps;
	}

	public void setReps(Integer reps) {
		this.reps = reps;
	}

	@Override
	public String toString() {
		return "PerformedSetDTO [setIdx=" + setIdx + ", exerciseRecordId=" + exerciseRecordId + ", routineItemId="
				+ routineItemId + ", weight=" + weight + ", reps=" + reps + "]";
	}
}
