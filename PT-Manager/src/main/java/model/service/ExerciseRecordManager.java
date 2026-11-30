package model.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.dao.jdbc.ExerciseRecordDAO;
import model.dto.ExerciseRecordDTO;
import model.dto.PerformedSetDTO;
import model.dto.RecordRoutineItemDTO;
import model.dto.RoutineDTO;
import model.service.exception.RecordNotFoundException;

/*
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
		boolean routineChanged = !java.util.Objects.equals(saved.getRoutineType(), rec.getRoutineType());
		if (routineChanged) {
			checkRoutine(rec);
		}
		// 루틴 바꾸면 예전 루틴 운동 기준으로 저장한 세트는 안 맞아서 같이 지움
		int result = exerciseRecordDAO.update(rec, routineChanged);
		if (result == 0) {
			throw new RecordNotFoundException("운동 기록(" + rec.getExerciseRecordId() + ")을 찾을 수 없습니다.");
		}
		return result;
	}

	/*
	 * 상세보기 옆에 띄울 루틴 세부 내용 + 실제로 한 세트
	 * - 운동, 부위, 목표(PT로 배정받은 경우만)를 가져오고
	 * - 이 기록에 저장된 세트를 운동별로 붙여줌
	 * 루틴 선택 안 한 기록이면 빈 리스트
	 */
	public List<RecordRoutineItemDTO> findRoutineDetail(ExerciseRecordDTO rec) throws SQLException {
		if (rec.getRoutineType() == null) return new ArrayList<RecordRoutineItemDTO>();

		int routineId = Integer.parseInt(rec.getRoutineType());
		List<RecordRoutineItemDTO> items = exerciseRecordDAO.findRoutineItems(routineId, rec.getUserId());

		Map<Integer, RecordRoutineItemDTO> byId = new HashMap<Integer, RecordRoutineItemDTO>();
		for (RecordRoutineItemDTO item : items) {
			byId.put(item.getRoutineItemId(), item);
		}
		for (PerformedSetDTO set : exerciseRecordDAO.findSets(rec.getExerciseRecordId(), rec.getUserId())) {
			RecordRoutineItemDTO item = byId.get(set.getRoutineItemId());
			if (item != null) item.getSets().add(set);
		}
		return items;
	}

	/*
	 * 실제로 한 세트 저장 (상세 화면에서 입력한 걸 통째로 바꿔 넣음)
	 * - 본인 기록인지, 루틴 고른 기록인지 확인
	 * - 이 루틴에 들어있는 운동의 세트인지 확인 (폼 값 조작 막기)
	 * - 무게 1~500, 횟수 1~200 (DB CHECK 조건이랑 맞춤)
	 */
	public int savePerformedSets(long recordId, String userId, List<PerformedSetDTO> sets)
			throws SQLException, RecordNotFoundException {
		ExerciseRecordDTO rec = getExerciseRecord(recordId, userId);
		if (rec.getRoutineType() == null) {
			throw new IllegalArgumentException("루틴을 선택한 기록만 세트를 입력할 수 있습니다.");
		}

		// 아무것도 안 넣고 저장 누른 경우 (원래 세트가 있었으면 전부 지우는 걸로 보고 그대로 진행)
		if (sets.isEmpty() && exerciseRecordDAO.findSets(recordId, userId).isEmpty()) {
			throw new IllegalArgumentException("입력한 세트가 없습니다. 무게와 횟수를 입력하세요.");
		}

		List<Integer> itemIds = new ArrayList<Integer>();
		for (RecordRoutineItemDTO item : exerciseRecordDAO.findRoutineItems(Integer.parseInt(rec.getRoutineType()), userId)) {
			itemIds.add(item.getRoutineItemId());
		}
		for (PerformedSetDTO set : sets) {
			if (!itemIds.contains(set.getRoutineItemId())) {
				throw new IllegalArgumentException("이 루틴에 없는 운동입니다. 화면을 새로고침한 뒤 다시 입력하세요.");
			}
			if (set.getWeight() == null || set.getWeight() < 1 || set.getWeight() > 500) {
				throw new IllegalArgumentException("무게는 1~500kg 사이로 입력하세요.");
			}
			if (set.getReps() == null || set.getReps() < 1 || set.getReps() > 200) {
				throw new IllegalArgumentException("횟수는 1~200회 사이로 입력하세요.");
			}
		}
		return exerciseRecordDAO.replaceSets(recordId, userId, sets);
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