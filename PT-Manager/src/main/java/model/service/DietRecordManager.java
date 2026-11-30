package model.service;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import model.dao.jdbc.DietRecordDAO;
import model.dto.DietRecordDTO;
import model.service.exception.RecordNotFoundException;

/**
 * 식단 기록 관리 (싱글톤)
 */
public class DietRecordManager {
	private static DietRecordManager recordMan = new DietRecordManager();
	private DietRecordDAO dietRecordDAO;

	private DietRecordManager() {
		try {
			dietRecordDAO = new DietRecordDAO();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static DietRecordManager getInstance() {
		return recordMan;
	}

	public int createDietRecord(DietRecordDTO rec) throws SQLException {
		validate(rec);
		int result = dietRecordDAO.insert(rec);
		if (result == 0) {
			throw new SQLException("식단 기록을 등록하지 못했습니다.");
		}
		return result;
	}

	/* 목록 조회 */
	public List<DietRecordDTO> findDietRecords(String userId, Date startDate, Date endDate)
			throws SQLException {
		if (startDate != null && endDate != null && startDate.after(endDate)) {
			throw new IllegalArgumentException("시작일이 종료일보다 늦습니다.");
		}
		return dietRecordDAO.findRecords(userId, startDate, endDate);
	}

	public DietRecordDTO getDietRecord(long recordId, String userId)
			throws SQLException, RecordNotFoundException {
		DietRecordDTO rec = dietRecordDAO.findById(recordId, userId);
		if (rec == null) {
			throw new RecordNotFoundException("식단 기록(" + recordId + ")을 찾을 수 없습니다.");
		}
		return rec;
	}

	/* 수정 - 수정된 행이 없으면 예외 */
	public int updateDietRecord(DietRecordDTO rec) throws SQLException, RecordNotFoundException {
		validate(rec);
		int result = dietRecordDAO.update(rec);
		if (result == 0) {
			throw new RecordNotFoundException("식단 기록(" + rec.getDietRecordId() + ")을 찾을 수 없습니다.");
		}
		return result;
	}

	public int deleteDietRecord(long recordId, String userId) throws SQLException, RecordNotFoundException {
		int result = dietRecordDAO.delete(recordId, userId);
		if (result == 0) {
			throw new RecordNotFoundException("식단 기록(" + recordId + ")을 찾을 수 없습니다.");
		}
		return result;
	}

	/* 입력값 검사 */
	private void validate(DietRecordDTO rec) {
		if (rec.getMealDate() == null) {
			throw new IllegalArgumentException("식사 날짜를 입력하세요.");
		}
		if (rec.getEatTime() == null) {
			throw new IllegalArgumentException("식사 시간을 입력하세요.");
		}
		if (rec.getFoodName() == null) {
			throw new IllegalArgumentException("음식 이름을 입력하세요.");
		}
		if (rec.getAmount() != null && rec.getAmount() < 0) {
			throw new IllegalArgumentException("섭취량을 확인하세요.");
		}
	}
}
