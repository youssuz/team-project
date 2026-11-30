package model.service;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import model.dao.jdbc.DietRecordDAO;
import model.dto.DietRecordDTO;
import model.service.exception.RecordNotFoundException;


/**
 * 식단 기록 관리 (싱글톤)
 * Controller에서는 이 클래스만 쓰고 DAO는 여기서만 부름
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

	/* 등록 */
	public int createDietRecord(DietRecordDTO rec) throws SQLException {
		return dietRecordDAO.insert(rec);
	}

	/* 목록 조회 (날짜가 null이면 전체), 시작일이 종료일보다 늦으면 예외 */
	public List<DietRecordDTO> findDietRecords(String userId, Date startDate, Date endDate)
			throws SQLException {
		if (startDate != null && endDate != null && startDate.after(endDate)) {
			throw new IllegalArgumentException("시작일이 종료일보다 늦습니다.");
		}
		return dietRecordDAO.findRecords(userId, startDate, endDate);
	}

	/* 상세 조회 - 없거나 본인 기록이 아니면 예외 */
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
		int result = dietRecordDAO.update(rec);
		if (result == 0) {
			throw new RecordNotFoundException("식단 기록(" + rec.getDietRecordId() + ")을 찾을 수 없습니다.");
		}
		return result;
	}

	/* 삭제 - 삭제된 행이 없으면 예외 */
	public int deleteDietRecord(long recordId, String userId) throws SQLException, RecordNotFoundException {
		int result = dietRecordDAO.delete(recordId, userId);
		if (result == 0) {
			throw new RecordNotFoundException("식단 기록(" + recordId + ")을 찾을 수 없습니다.");
		}
		return result;
	}
}