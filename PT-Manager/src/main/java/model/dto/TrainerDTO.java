package model.dto;

public class TrainerDTO {
	private String trainerId;
	private String name;
	private String phone;
	private String email;
	private int careerYear;
	private String introduction;
	
	public String getTrainerId() {
		return trainerId;
	}
	public void setTrainerId(String trainerId) {
		this.trainerId = trainerId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getCareerYear() {
		return careerYear;
	}
	public void setCareerYear(int careerYear) {
		this.careerYear = careerYear;
	}
	public String getIntroduction() {
		return introduction;
	}
	public void setIntroduction(String introduction) {
		this.introduction = introduction;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	
	public String toString() {
        return "Trainer [trainerId=" + trainerId + ", introduction=" + introduction + ", careerYear=" + careerYear
                + "]";
    }
}
