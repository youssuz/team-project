package model.dto;

import java.time.LocalDate;
import java.util.List;

public class RoutineDTO {
	private int routineId = 0;
	private String routineName = null;
	private LocalDate createdDate = null;
	private String creatorName = null;
    private String note = null;
    
	private String creatorId = null;

    private List<RoutineItemDTO> items;
    private List<RoutinePlanDTO> plans;
    
	public RoutineDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	public RoutineDTO(int routineId, String routineName, LocalDate createdDate, String creatorName, String note) {
		super();
		this.routineId = routineId;
		this.routineName = routineName;
		this.createdDate = createdDate;
		this.creatorName = creatorName;
		this.note = note;
	}

	public RoutineDTO(String routineName, LocalDate createdDate, String note, String creatorId) {
        super();
        this.routineName = routineName;
        this.createdDate = createdDate;
        this.note = note;
        this.creatorId = creatorId;
    }

    public RoutineDTO(int routineId, String routineName, String note, String creatorId) {
        super();
        this.routineId = routineId;
        this.routineName = routineName;
        this.note = note;
        this.creatorId = creatorId;
    }

    public int getRoutineId() {
		return routineId;
	}

	public void setRoutineId(int routineId) {
		this.routineId = routineId;
	}

	public String getRoutineName() {
		return routineName;
	}

	public void setRoutineName(String routineName) {
		this.routineName = routineName;
	}

	public LocalDate getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDate createdDate) {
		this.createdDate = createdDate;
	}

	public String getCreatorName() {
		return creatorName;
	}

	public void setCreatorName(String creatorName) {
		this.creatorName = creatorName;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

   public List<RoutineItemDTO> getItems() {
        return items;
    }

    public void setItems(List<RoutineItemDTO> items) {
        this.items = items;
    }

    public List<RoutinePlanDTO> getPlans() {
        return plans;
    }

    public void setPlans(List<RoutinePlanDTO> plans) {
        this.plans = plans;
    }

	@Override
	public String toString() {
		return "RoutineDTO [routineId=" + routineId + ", routineName=" + routineName + ", createdDate=" + createdDate
				+ ", creatorName=" + creatorName + ", note=" + note + "]";
	}
}