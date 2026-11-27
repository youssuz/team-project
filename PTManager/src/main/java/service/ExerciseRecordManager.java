package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import persistence.dao.ExerciseRecordDAO;
import service.dto.ExerciseRecordDTO;
import service.dto.RoutineDTO;
import service.dto.RoutineItemDTO;
import service.dto.RoutinePlanDTO;

/**
 * 운동 기록 관리 (싱글톤)
 * Controller에서는 이 클래스만 쓰고 DAO는 여기서만 부름
 */
public class ExerciseRecordManager {
	private static ExerciseRecordManager recordMan = new ExerciseRecordManager();
	private ExerciseRecordDAO exerciseRecordDAO;

	private ExerciseRecordManager() {
		try {
			exerciseRecordDAO = new ExerciseRecordDAO();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static ExerciseRecordManager getInstance() {
		return recordMan;
	}

	/* 등록 - 루틴 골랐으면 쓸 수 있는 루틴인지 먼저 확인 */
	public int createExerciseRecord(ExerciseRecordDTO rec) throws SQLException {
		checkRoutine(rec);
		return exerciseRecordDAO.insert(rec);
	}

	/* 루틴 드롭다운 목록 (내가 만든 루틴 + 나한테 배정된 루틴) */
	public List<RoutineDTO> findSelectableRoutines(String userId) throws SQLException {
		return exerciseRecordDAO.findSelectableRoutines(userId);
	}

	/* 고른 루틴이 드롭다운 목록에 있는 건지 확인 (폼 값 조작해서 남의 루틴 넣는 거 막기) */
	private void checkRoutine(ExerciseRecordDTO rec) throws SQLException {
		String routineType = rec.getRoutineType();
		if (routineType == null) return;	// 루틴 선택 안 함
		for (RoutineDTO routine : exerciseRecordDAO.findSelectableRoutines(rec.getUserId())) {
			if (String.valueOf(routine.getRoutineId()).equals(routineType)) return;
		}
		throw new IllegalArgumentException("선택한 루틴을 사용할 수 없습니다. 루틴을 다시 선택하세요.");
	}

	/* 목록 조회 (날짜가 null이면 전체), 시작일이 종료일보다 늦으면 예외 */
	public List<ExerciseRecordDTO> findExerciseRecords(String userId, Date startDate, Date endDate)
			throws SQLException {
		if (startDate != null && endDate != null && startDate.after(endDate)) {
			throw new IllegalArgumentException("시작일이 종료일보다 늦습니다.");
		}
		return exerciseRecordDAO.findRecords(userId, startDate, endDate);
	}

	/* 상세 조회 - 없거나 본인 기록이 아니면 예외 */
	public ExerciseRecordDTO getExerciseRecord(long recordId, String userId)
			throws SQLException, RecordNotFoundException {
		ExerciseRecordDTO rec = exerciseRecordDAO.findById(recordId, userId);
		if (rec == null) {
			throw new RecordNotFoundException("운동 기록(" + recordId + ")을 찾을 수 없습니다.");
		}
		return rec;
	}

	/* 수정 - 수정된 행이 없으면 예외 */
	public int updateExerciseRecord(ExerciseRecordDTO rec) throws SQLException, RecordNotFoundException {
		// 루틴 안 바꿨으면 검사 안 함 (PT 끝나서 목록에서 빠진 루틴이어도 예전 기록은 수정되게)
		ExerciseRecordDTO saved = exerciseRecordDAO.findById(rec.getExerciseRecordId(), rec.getUserId());
		if (saved == null) {
			throw new RecordNotFoundException("운동 기록(" + rec.getExerciseRecordId() + ")을 찾을 수 없습니다.");
		}
		if (!java.util.Objects.equals(saved.getRoutineType(), rec.getRoutineType())) {
			checkRoutine(rec);
		}
		int result = exerciseRecordDAO.update(rec);
		if (result == 0) {
			throw new RecordNotFoundException("운동 기록(" + rec.getExerciseRecordId() + ")을 찾을 수 없습니다.");
		}
		return result;
	}

	/*
	 * 상세보기 옆에 띄울 루틴 세부 내용 (팀 RoutineManager 기능 그대로 씀)
	 * - PT로 배정받은 루틴이면 목표 무게/횟수/세트까지 (findRoutinePlans)
	 * - 아니면(트레이너가 만든 루틴 등) 운동이랑 부위만 (findRoutineItems) → 목표 값은 비워둠
	 * 루틴 선택 안 한 기록이면 빈 리스트
	 */
	public List<RoutinePlanDTO> findRoutineDetail(ExerciseRecordDTO rec) throws SQLException {
		List<RoutinePlanDTO> result = new ArrayList<RoutinePlanDTO>();
		if (rec.getRoutineType() == null) return result;

		int routineId = Integer.parseInt(rec.getRoutineType());
		RoutineManager routineMan = RoutineManager.getInstance();
		Integer ptId = exerciseRecordDAO.findPersonalTrainingId(routineId, rec.getUserId());
		if (ptId != null) {
			return routineMan.findRoutinePlans(routineId, ptId);
		}
		for (RoutineItemDTO item : routineMan.findRoutineItems(routineId)) {
			RoutinePlanDTO plan = new RoutinePlanDTO();
			plan.setEName(item.getEName());
			plan.setBodyPartList(item.getBodyPartList());
			result.add(plan);
		}
		return result;
	}

	/* 삭제 - 삭제된 행이 없으면 예외 */
	public int deleteExerciseRecord(long recordId, String userId) throws SQLException, RecordNotFoundException {
		int result = exerciseRecordDAO.delete(recordId, userId);
		if (result == 0) {
			throw new RecordNotFoundException("운동 기록(" + recordId + ")을 찾을 수 없습니다.");
		}
		return result;
	}
}
