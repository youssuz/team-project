package model.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.dao.jdbc.ExerciseRecordDAO;
import model.dto.ExerciseRecordDTO;
import model.dto.PerformedSetDTO;
import model.dto.RecordRoutineItemDTO;
import model.dto.RoutineDTO;
import model.service.exception.RecordNotFoundException;

/**
 * 운동 기록 관리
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

	/* 등록 */
	public int createExerciseRecord(ExerciseRecordDTO rec) throws SQLException {
		validate(rec);
		checkRoutine(rec);
		int result = exerciseRecordDAO.insert(rec);
		if (result == 0) {
			throw new SQLException("운동 기록을 등록하지 못했습니다.");
		}
		return result;
	}

	public List<RoutineDTO> findSelectableRoutines(String userId) throws SQLException {
		return exerciseRecordDAO.findSelectableRoutines(userId);
	}

	/* 목록 조회 (날짜가 null이면 전체) */
	public List<ExerciseRecordDTO> findExerciseRecords(String userId, Date startDate, Date endDate)
			throws SQLException {
		if (startDate != null && endDate != null && startDate.after(endDate)) {
			throw new IllegalArgumentException("시작일이 종료일보다 늦습니다.");
		}
		return exerciseRecordDAO.findRecords(userId, startDate, endDate);
	}

	public ExerciseRecordDTO getExerciseRecord(long recordId, String userId)
			throws SQLException, RecordNotFoundException {
		ExerciseRecordDTO rec = exerciseRecordDAO.findById(recordId, userId);
		if (rec == null) {
			throw new RecordNotFoundException("운동 기록(" + recordId + ")을 찾을 수 없습니다.");
		}
		return rec;
	}

	/* 수정 (루틴은 수정 X) */
	public int updateExerciseRecord(ExerciseRecordDTO rec) throws SQLException, RecordNotFoundException {
		validate(rec);
		int result = exerciseRecordDAO.update(rec);
		if (result == 0) {
			throw new RecordNotFoundException("운동 기록(" + rec.getExerciseRecordId() + ")을 찾을 수 없습니다.");
		}
		return result;
	}

	public int deleteExerciseRecord(long recordId, String userId) throws SQLException, RecordNotFoundException {
		int result = exerciseRecordDAO.delete(recordId, userId);
		if (result == 0) {
			throw new RecordNotFoundException("운동 기록(" + recordId + ")을 찾을 수 없습니다.");
		}
		return result;
	}

	// 상세보기 옆에 띄울 루틴 운동 + 세트
	public List<RecordRoutineItemDTO> findRoutineDetail(ExerciseRecordDTO rec) throws SQLException {
		if (rec.getRoutineType() == null) {
			return new ArrayList<RecordRoutineItemDTO>();
		}

		int routineId = Integer.parseInt(rec.getRoutineType());
		List<RecordRoutineItemDTO> items = exerciseRecordDAO.findRoutineItems(routineId, rec.getUserId());

		// routineItemId로 찾으려고 map에 넣음
		Map<Integer, RecordRoutineItemDTO> itemMap = new HashMap<Integer, RecordRoutineItemDTO>();
		for (RecordRoutineItemDTO item : items) {
			itemMap.put(item.getRoutineItemId(), item);
		}

		List<PerformedSetDTO> sets = exerciseRecordDAO.findSets(rec.getExerciseRecordId(), rec.getUserId());
		for (PerformedSetDTO set : sets) {
			RecordRoutineItemDTO item = itemMap.get(set.getRoutineItemId());
			if (item != null) {
				item.getSets().add(set);
			}
		}
		return items;
	}

	// 세트 추가
	public int addPerformedSet(long recordId, String userId, int routineItemId, double weight, int reps)
			throws SQLException, RecordNotFoundException {
		ExerciseRecordDTO rec = getExerciseRecord(recordId, userId);
		if (rec.getRoutineType() == null) {
			throw new IllegalArgumentException("루틴을 선택한 기록만 세트를 입력할 수 있습니다.");
		}
		if (weight < 1 || weight > 500) {
			throw new IllegalArgumentException("무게는 1~500kg 사이로 입력하세요.");
		}
		if (reps < 1 || reps > 200) {
			throw new IllegalArgumentException("횟수는 1~200회 사이로 입력하세요.");
		}

		int setIdx = exerciseRecordDAO.getNextSetIdx(recordId, routineItemId);
		PerformedSetDTO set = new PerformedSetDTO(setIdx, recordId, routineItemId, weight, reps);
		int result = exerciseRecordDAO.insertSet(set);
		if (result == 0) {
			throw new SQLException("세트 기록을 저장하지 못했습니다.");
		}
		return result;
	}

	public int removePerformedSet(long recordId, String userId, int routineItemId, int setIdx)
			throws SQLException, RecordNotFoundException {
		getExerciseRecord(recordId, userId);
		return exerciseRecordDAO.deleteSet(recordId, routineItemId, setIdx);
	}

	/* 입력값 검사 */
	private void validate(ExerciseRecordDTO rec) {
		if (rec.getExerciseDate() == null) {
			throw new IllegalArgumentException("운동 날짜를 입력하세요.");
		}
		if (rec.getDuration() != null && rec.getDuration() <= 0) {
			throw new IllegalArgumentException("운동 시간을 확인하세요.");
		}
	}

	/* 쓸 수 있는 루틴인지 확인 */
	private void checkRoutine(ExerciseRecordDTO rec) throws SQLException {
		String routineType = rec.getRoutineType();
		if (routineType == null) {
			return;	// 루틴 선택 안 함
		}

		List<RoutineDTO> routines = exerciseRecordDAO.findSelectableRoutines(rec.getUserId());
		for (RoutineDTO routine : routines) {
			String routineId = String.valueOf(routine.getRoutineId());
			if (routineId.equals(routineType)) {
				return;
			}
		}
		throw new IllegalArgumentException("선택한 루틴을 사용할 수 없습니다. 루틴을 다시 선택하세요.");
	}
}
