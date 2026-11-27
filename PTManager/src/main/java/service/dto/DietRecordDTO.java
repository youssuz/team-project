package service.dto;

import java.util.Date;

// DietRecord 테이블 DTO
public class DietRecordDTO {
	private Long dietRecordId;		// 기록 번호 (comm_seq로 생성)
	private Date mealDate;			// 식사 날짜
	private Date eatTime;			// 먹은 시간 (DATE 컬럼이라 날짜+시간 같이 저장됨)
	private String foodName;		// 음식 이름
	private Double amount;			// 섭취량
	private String memo;			// 메모
	private String userId;			// 작성자 아이디

	public DietRecordDTO() { }

	public DietRecordDTO(Long dietRecordId, Date mealDate, Date eatTime, String foodName,
			Double amount, String memo, String userId) {
		this.dietRecordId = dietRecordId;
		this.mealDate = mealDate;
		this.eatTime = eatTime;
		this.foodName = foodName;
		this.amount = amount;
		this.memo = memo;
		this.userId = userId;
	}

	public Long getDietRecordId() {
		return dietRecordId;
	}

	public void setDietRecordId(Long dietRecordId) {
		this.dietRecordId = dietRecordId;
	}

	public Date getMealDate() {
		return mealDate;
	}

	public void setMealDate(Date mealDate) {
		this.mealDate = mealDate;
	}

	public Date getEatTime() {
		return eatTime;
	}

	public void setEatTime(Date eatTime) {
		this.eatTime = eatTime;
	}

	public String getFoodName() {
		return foodName;
	}

	public void setFoodName(String foodName) {
		this.foodName = foodName;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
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
		return "DietRecordDTO [dietRecordId=" + dietRecordId + ", mealDate=" + mealDate + ", eatTime=" + eatTime
				+ ", foodName=" + foodName + ", amount=" + amount + ", memo=" + memo + ", userId=" + userId + "]";
	}
}
