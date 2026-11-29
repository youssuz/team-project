package service.dto;

import java.sql.Date;

// ExerciseRecord 테이블 DTO
// routineType에는 루틴 이름 말고 routineId를 문자열로 저장함 (VARCHAR2(5)라서 이름은 안 들어감)
public class ExerciseRecordDTO {
	private long exerciseRecordId;	// 기록 번호 (comm_seq로 생성)
	private String routineType;		// 수행한 루틴 번호(routineId), 선택 안 하면 null
	private String routineName;		// 화면에 보여줄 루틴 이름 (조회할 때 조인해서 가져옴, DB에 저장 X)
	private Date exerciseDate;		// 운동 날짜
	private Integer duration;		// 운동 시간 (분)
	private String amount;			// 운동량 (자유롭게 입력, ex. 벤치프레스 60kg 5x5)
	private String memo;			// 메모
	private String userId;			// 작성자 아이디

	public ExerciseRecordDTO() {
	}

	public ExerciseRecordDTO(long exerciseRecordId, Date exerciseDate, Integer duration,
			String amount, String memo, String userId) {
		this.exerciseRecordId = exerciseRecordId;
		this.exerciseDate = exerciseDate;
		this.duration = duration;
		this.amount = amount;
		this.memo = memo;
		this.userId = userId;
	}

	public long getExerciseRecordId() {
		return exerciseRecordId;
	}

	public void setExerciseRecordId(long exerciseRecordId) {
		this.exerciseRecordId = exerciseRecordId;
	}

	public String getRoutineType() {
		return routineType;
	}

	public void setRoutineType(String routineType) {
		this.routineType = routineType;
	}

	public String getRoutineName() {
		return routineName;
	}

	public void setRoutineName(String routineName) {
		this.routineName = routineName;
	}

	public Date getExerciseDate() {
		return exerciseDate;
	}

	public void setExerciseDate(Date exerciseDate) {
		this.exerciseDate = exerciseDate;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	@Override
	public String toString() {
		return "ExerciseRecordDTO [exerciseRecordId=" + exerciseRecordId + ", routineType=" + routineType
				+ ", routineName=" + routineName + ", exerciseDate=" + exerciseDate
				+ ", duration=" + duration + ", amount=" + amount + ", memo=" + memo + ", userId=" + userId + "]";
	}
}
