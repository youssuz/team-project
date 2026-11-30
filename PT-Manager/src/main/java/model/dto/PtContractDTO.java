package model.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PtContractDTO {
	private int ptContractId = 0;
	private String dayOfTheWeek = null;
	private LocalDateTime trainingAt = null;
	private String note = null;
	private String status = null;
	private String tName = null;
	private String tPhone = null;
	private String mName = null;
	private String mPhone = null;
	
	public PtContractDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
	public PtContractDTO(int ptContractId, String dayOfTheWeek, LocalDateTime trainingAt, String note, String status,
			String tName, String tPhone, String mName, String mPhone) {
		super();
		this.ptContractId = ptContractId;
		this.dayOfTheWeek = dayOfTheWeek;
		this.trainingAt = trainingAt;
		this.note = note;
		this.status = status;
		this.tName = tName;
		this.tPhone = tPhone;
		this.mName = mName;
		this.mPhone = mPhone;
	}
	public int getPtContractId() {
		return ptContractId;
	}
	public void setPtContractId(int ptContractId) {
		this.ptContractId = ptContractId;
	}
	public String getDayOfTheWeek() {
		return dayOfTheWeek;
	}
	public void setDayOfTheWeek(String dayOfTheWeek) {
		this.dayOfTheWeek = dayOfTheWeek;
	}
	public LocalDateTime getTrainingAt() {
		return trainingAt;
	}
	public void setTrainingAt(LocalDateTime trainingAt) {
		this.trainingAt = trainingAt;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String gettName() {
		return tName;
	}
	public void settName(String tName) {
		this.tName = tName;
	}
	public String gettPhone() {
		return tPhone;
	}
	public void settPhone(String tPhone) {
		this.tPhone = tPhone;
	}
	public String getmName() {
		return mName;
	}
	public void setmName(String mName) {
		this.mName = mName;
	}
	public String getmPhone() {
		return mPhone;
	}
	public void setmPhone(String mPhone) {
		this.mPhone = mPhone;
	}

	public String getTrainingTime() {
	    return trainingAt == null ? null : trainingAt.format(DateTimeFormatter.ofPattern("HH:mm"));
	}
	@Override
	public String toString() {
		return "MembershipDTO [ptContractId=" + ptContractId + ", dayOfTheWeek=" + dayOfTheWeek
				+ ", trainingAt=" + trainingAt + ", note=" + note + ", status=" + status + ", tName=" + tName
				+ ", tPhone=" + tPhone + ", mName=" + mName + ", mPhone=" + mPhone + "]";
	}
}