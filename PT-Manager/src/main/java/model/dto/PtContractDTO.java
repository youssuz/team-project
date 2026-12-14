package model.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PtContractDTO {
	private int ptContractId = 0;
	
    private LocalDate startDate = null;
    private LocalDate endDate = null;
    
	private String dayOfTheWeek = null;
	private LocalDateTime trainingAt = null;
	private String note = null;
	private String status = null;
	private String tName = null;
	private String tPhone = null;
	private String mName = null;
	private String mPhone = null;
	
	private String trainerId = null;
	private String memberId = null;
	
	public PtContractDTO() {
		super();
		// TODO Auto-generated constructor stub
	}
	
   public PtContractDTO(int ptContractId, LocalDate startDate, LocalDate endDate, String dayOfTheWeek,
            LocalDateTime trainingAt, String note, String trainerId) {
        super();
        this.ptContractId = ptContractId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.dayOfTheWeek = dayOfTheWeek;
        this.trainingAt = trainingAt;
        this.note = note;
        this.trainerId = trainerId;
    }
	public PtContractDTO(LocalDate startDate, LocalDate endDate, String dayOfTheWeek,
            LocalDateTime trainingAt, String note, String trainerId, String memberId) {
        super();
        this.startDate = startDate;
        this.endDate = endDate;
        this.dayOfTheWeek = dayOfTheWeek;
        this.trainingAt = trainingAt;
        this.note = note;
        this.trainerId = trainerId;
        this.memberId = memberId;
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
    public LocalDate getStartDate() {
        return startDate;
    }
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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

	public String getTrainerId() {
        return trainerId;
    }
    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }
    public String getMemberId() {
        return memberId;
    }
    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }
    
    public String getTrainingTime() {
	    return trainingAt == null ? null : trainingAt.format(DateTimeFormatter.ofPattern("HH:mm"));
	}
	public String getDayOfWeekKo() {
	    return switch (dayOfTheWeek) {
        case "MON" -> "월요일";
        case "TUE" -> "화요일";
        case "WED" -> "수요일";
        case "THU" -> "목요일";
        case "FRI" -> "금요일";
        case "SAT" -> "토요일";
        case "SUN" -> "일요일";
        default -> "—";
        };
	}
	
    @Override
    public String toString() {
        return "PtContractDTO [ptContractId=" + ptContractId + ", dayOfTheWeek=" + dayOfTheWeek + ", startDate="
                + startDate + ", endDate=" + endDate + ", trainingAt=" + trainingAt + ", note=" + note + ", status="
                + status + ", tName=" + tName + ", tPhone=" + tPhone + ", mName=" + mName + ", mPhone=" + mPhone + "]";
    }
}