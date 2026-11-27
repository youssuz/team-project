package persistence.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import persistence.util.JDBCUtil;
import service.dto.DietRecordDTO;

/**
 * 식단 기록(DietRecord) DAO
 * - 팀 공통 JDBCUtil 사용
 * - 조회/수정/삭제는 userId 조건을 같이 걸어서 본인 기록만 건드리게 함
 */
public class DietRecordDAO {
	private JDBCUtil jdbcUtil = null;

	private static final String SELECT_RECORD =
			"SELECT \"dietRecordId\", \"mealDate\", \"eatTime\", \"foodName\", \"amount\", \"memo\", \"userId\" "
			+ "FROM \"DietRecord\" ";

	public DietRecordDAO() {
		jdbcUtil = new JDBCUtil();	// JDBCUtil 객체 생성
	}

	/* 식단 기록 등록 - 성공 시 1 */
	public int insert(DietRecordDTO rec) throws SQLException {
		String sql = "INSERT INTO \"DietRecord\" "
				+ "(\"dietRecordId\", \"eatTime\", \"mealDate\", \"foodName\", \"amount\", \"memo\", \"userId\") "
				+ "VALUES (\"comm_seq\".NEXTVAL, ?, ?, ?, ?, ?, ?)";
		Object[] param = new Object[] { toTimestamp(rec.getEatTime()), toSqlDate(rec.getMealDate()),
				rec.getFoodName(), rec.getAmount(), rec.getMemo(), rec.getUserId() };
		jdbcUtil.setSqlAndParameters(sql, param);

		try {
			int result = jdbcUtil.executeUpdate();
			jdbcUtil.commit();
			return result;
		} catch (Exception ex) {
			rollback();
			throw new SQLException("식단 기록을 등록하지 못했습니다. " + ex.getMessage(), ex);
		} finally {
			jdbcUtil.close();	// resource 반환
		}
	}

	/* 식단 기록 목록 - startDate, endDate가 null이면 날짜 조건 없이 전체, 최신순 */
	public List<DietRecordDTO> findRecords(String userId, Date startDate, Date endDate) throws SQLException {
		StringBuilder sql = new StringBuilder(SELECT_RECORD).append("WHERE \"userId\" = ? ");
		List<Object> param = new ArrayList<Object>();
		param.add(userId);
		if (startDate != null) {
			sql.append("AND \"mealDate\" >= ? ");
			param.add(toSqlDate(startDate));
		}
		if (endDate != null) {
			sql.append("AND \"mealDate\" < ? ");	// 종료일 다음날보다 작게 해서 종료일까지 포함되게
			param.add(nextDay(endDate));
		}
		sql.append("ORDER BY \"mealDate\" DESC, \"eatTime\" DESC, \"dietRecordId\" DESC");
		jdbcUtil.setSqlAndParameters(sql.toString(), param.toArray());

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			List<DietRecordDTO> list = new ArrayList<DietRecordDTO>();
			while (rs.next()) {
				list.add(toDTO(rs));
			}
			return list;
		} catch (Exception ex) {
			throw new SQLException("식단 기록 목록을 불러오지 못했습니다.", ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/* 기록 상세 조회 (본인 기록만, 없으면 null) */
	public DietRecordDTO findById(long recordId, String userId) throws SQLException {
		String sql = SELECT_RECORD + "WHERE \"dietRecordId\" = ? AND \"userId\" = ?";
		jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, userId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			if (rs.next()) {
				return toDTO(rs);
			}
			return null;
		} catch (Exception ex) {
			throw new SQLException("식단 기록을 불러오지 못했습니다.", ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/* 식단 기록 수정 - 본인 기록만 수정됨, 성공 시 1 */
	public int update(DietRecordDTO rec) throws SQLException {
		String sql = "UPDATE \"DietRecord\" "
				+ "SET \"eatTime\" = ?, \"mealDate\" = ?, \"foodName\" = ?, \"amount\" = ?, \"memo\" = ? "
				+ "WHERE \"dietRecordId\" = ? AND \"userId\" = ?";
		Object[] param = new Object[] { toTimestamp(rec.getEatTime()), toSqlDate(rec.getMealDate()),
				rec.getFoodName(), rec.getAmount(), rec.getMemo(), rec.getDietRecordId(), rec.getUserId() };
		jdbcUtil.setSqlAndParameters(sql, param);

		try {
			int result = jdbcUtil.executeUpdate();
			jdbcUtil.commit();
			return result;
		} catch (Exception ex) {
			rollback();
			throw new SQLException("식단 기록을 수정하지 못했습니다. " + ex.getMessage(), ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/* 식단 기록 삭제 - 본인 기록만 삭제됨, 성공 시 1 */
	public int delete(long recordId, String userId) throws SQLException {
		String sql = "DELETE FROM \"DietRecord\" WHERE \"dietRecordId\" = ? AND \"userId\" = ?";
		jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, userId });

		try {
			int result = jdbcUtil.executeUpdate();
			jdbcUtil.commit();
			return result;
		} catch (Exception ex) {
			rollback();
			throw new SQLException("식단 기록을 삭제하지 못했습니다. " + ex.getMessage(), ex);
		} finally {
			jdbcUtil.close();
		}
	}

	// ResultSet 한 행을 DTO로 옮김
	private DietRecordDTO toDTO(ResultSet rs) throws SQLException {
		DietRecordDTO rec = new DietRecordDTO();
		rec.setDietRecordId(rs.getLong("dietRecordId"));
		rec.setMealDate(rs.getDate("mealDate"));
		rec.setEatTime(rs.getTimestamp("eatTime"));	// 시간까지 필요해서 getDate 말고 getTimestamp
		rec.setFoodName(rs.getString("foodName"));
		double amount = rs.getDouble("amount");
		rec.setAmount(rs.wasNull() ? null : amount);
		rec.setMemo(rs.getString("memo"));
		rec.setUserId(rs.getString("userId"));
		return rec;
	}

	private void rollback() {
		try {
			jdbcUtil.rollback();
		} catch (Exception ignore) {
			// 연결 자체가 안 된 경우는 rollback할 게 없어서 무시
		}
	}

	private static java.sql.Date toSqlDate(Date date) {
		if (date == null) return null;
		if (date instanceof java.sql.Date) return (java.sql.Date) date;
		return new java.sql.Date(date.getTime());
	}

	private static Timestamp toTimestamp(Date date) {
		if (date == null) return null;
		if (date instanceof Timestamp) return (Timestamp) date;
		return new Timestamp(date.getTime());
	}

	private static java.sql.Date nextDay(Date date) {
		return java.sql.Date.valueOf(toSqlDate(date).toLocalDate().plusDays(1));
	}
}
