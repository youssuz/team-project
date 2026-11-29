package persistence.dao;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import persistence.util.JDBCUtil;
import service.dto.DietRecordDTO;

/**
 * 식단 기록 DAO
 */
public class DietRecordDAO {
	private JDBCUtil jdbcUtil = null;

	public DietRecordDAO() {
		jdbcUtil = new JDBCUtil();	// JDBCUtil 객체 생성
	}

	private static final String COLUMNS = "\"dietRecordId\", \"mealDate\", \"eatTime\", \"foodName\", \"amount\", \"memo\", \"userId\" ";

	/* 식단 기록 등록 - 성공 시 1 */
	public int insert(DietRecordDTO rec) {
		StringBuffer sql = new StringBuffer();
		sql.append("INSERT INTO \"DietRecord\" ");
		sql.append("(\"dietRecordId\", \"eatTime\", \"mealDate\", \"foodName\", \"amount\", \"memo\", \"userId\") ");
		sql.append("VALUES (\"comm_seq\".NEXTVAL, ?, ?, ?, ?, ?, ?)");

		Object[] param = new Object[] { rec.getEatTime(), rec.getMealDate(),
				rec.getFoodName(), rec.getAmount(), rec.getMemo(), rec.getUserId() };

		jdbcUtil.setSqlAndParameters(sql.toString(), param);

		int result = 0;
		try {
			result = jdbcUtil.executeUpdate();
			jdbcUtil.commit();
		} catch (Exception ex) {
			jdbcUtil.rollback();
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();	// resource 반환
		}
		return result;
	}

	/* 식단 기록 목록 - 최신순 */
	public List<DietRecordDTO> findRecords(String userId, Date startDate, Date endDate) {
		List<Object> params = new ArrayList<Object>();

		StringBuffer query = new StringBuffer();
		query.append("SELECT " + COLUMNS);
		query.append("FROM \"DietRecord\" ");
		query.append("WHERE \"userId\" = ? ");
		params.add(userId);

		if (startDate != null) {
			query.append("AND \"mealDate\" >= ? ");
			params.add(startDate);
		}
		if (endDate != null) {
			query.append("AND TRUNC(\"mealDate\") <= ? ");
			params.add(endDate);
		}
		query.append("ORDER BY \"mealDate\" DESC, \"eatTime\" DESC, \"dietRecordId\" DESC");

		jdbcUtil.setSqlAndParameters(query.toString(), params.toArray());

		List<DietRecordDTO> list = new ArrayList<DietRecordDTO>();
		try {
			ResultSet rs = jdbcUtil.executeQuery();
			while (rs.next()) {
				list.add(toDTO(rs));
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return list;
	}

	// 상세 조회 (없으면 null)
	public DietRecordDTO findById(long recordId, String userId) {
		StringBuffer query = new StringBuffer();
		query.append("SELECT " + COLUMNS);
		query.append("FROM \"DietRecord\" ");
		query.append("WHERE \"dietRecordId\" = ? AND \"userId\" = ?");

		jdbcUtil.setSqlAndParameters(query.toString(), new Object[] { recordId, userId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			if (rs.next()) {
				return toDTO(rs);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return null;
	}

	/* 식단 기록 수정 */
	public int update(DietRecordDTO rec) {
		StringBuffer sql = new StringBuffer();
		sql.append("UPDATE \"DietRecord\" SET ");
		sql.append("\"eatTime\" = ?, ");
		sql.append("\"mealDate\" = ?, ");
		sql.append("\"foodName\" = ?, ");
		sql.append("\"amount\" = ?, ");
		sql.append("\"memo\" = ? ");
		sql.append("WHERE \"dietRecordId\" = ? AND \"userId\" = ?");

		Object[] param = new Object[] { rec.getEatTime(), rec.getMealDate(),
				rec.getFoodName(), rec.getAmount(), rec.getMemo(), rec.getDietRecordId(), rec.getUserId() };

		jdbcUtil.setSqlAndParameters(sql.toString(), param);

		int result = 0;
		try {
			result = jdbcUtil.executeUpdate();
			jdbcUtil.commit();
		} catch (Exception ex) {
			jdbcUtil.rollback();
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return result;
	}

	/* 식단 기록 삭제 */
	public int delete(long recordId, String userId) {
		String sql = "DELETE FROM \"DietRecord\" WHERE \"dietRecordId\" = ? AND \"userId\" = ?";

		jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, userId });

		int result = 0;
		try {
			result = jdbcUtil.executeUpdate();
			jdbcUtil.commit();
		} catch (Exception ex) {
			jdbcUtil.rollback();
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return result;
	}

	// ResultSet 한 행을 DTO로 옮김
	private DietRecordDTO toDTO(ResultSet rs) throws SQLException {
		DietRecordDTO rec = new DietRecordDTO();
		rec.setDietRecordId(rs.getLong("dietRecordId"));
		rec.setMealDate(rs.getDate("mealDate"));
		rec.setEatTime(rs.getTimestamp("eatTime"));	// 시간까지 필요
		rec.setFoodName(rs.getString("foodName"));
		rec.setAmount(getNullableDouble(rs, "amount"));
		rec.setMemo(rs.getString("memo"));
		rec.setUserId(rs.getString("userId"));
		return rec;
	}

	/* rs.getDouble()은 NULL을 0.0으로 돌려주므로, NULL은 null로 유지 */
	private Double getNullableDouble(ResultSet rs, String column) throws SQLException {
		double value = rs.getDouble(column);
		if (rs.wasNull()) {
			return null;
		}
		return value;
	}
}
