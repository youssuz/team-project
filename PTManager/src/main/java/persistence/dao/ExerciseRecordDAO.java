package persistence.dao;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import persistence.util.JDBCUtil;
import service.dto.ExerciseRecordDTO;
import service.dto.PerformedSetDTO;
import service.dto.RecordRoutineItemDTO;
import service.dto.RoutineDTO;

/**
 * 운동 기록 DAO
 * - 조회/수정/삭제는 userId 조건 같이 걸어서 본인 기록만
 */
public class ExerciseRecordDAO {
	private JDBCUtil jdbcUtil = null;

	public ExerciseRecordDAO() {
		jdbcUtil = new JDBCUtil();	// JDBCUtil 객체 생성
	}

	// 루틴 이름도 같이 가져옴 (routineType이 문자열이라 TO_CHAR)
	private static final String SELECT_RECORD =
			"SELECT er.\"exerciseRecordId\", er.\"routineType\", r.\"routineName\", er.\"exerciseDate\", "
			+ "er.\"duration\", er.\"amount\", er.\"memo\", er.\"userId\" "
			+ "FROM \"ExerciseRecord\" er "
			+ "LEFT JOIN \"Routine\" r ON TO_CHAR(r.\"routineId\") = er.\"routineType\" ";

	/* 운동 기록 등록 */
	public int insert(ExerciseRecordDTO rec) {
		StringBuffer sql = new StringBuffer();
		sql.append("INSERT INTO \"ExerciseRecord\" ");
		sql.append("(\"exerciseRecordId\", \"routineType\", \"exerciseDate\", \"duration\", \"amount\", \"memo\", \"userId\") ");
		sql.append("VALUES (\"comm_seq\".NEXTVAL, ?, ?, ?, ?, ?, ?)");

		Object[] param = new Object[] { rec.getRoutineType(), rec.getExerciseDate(), rec.getDuration(),
				rec.getAmount(), rec.getMemo(), rec.getUserId() };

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

	/* 운동 기록 목록 */
	public List<ExerciseRecordDTO> findRecords(String userId, Date startDate, Date endDate) {
		List<Object> params = new ArrayList<Object>();

		StringBuffer query = new StringBuffer();
		query.append(SELECT_RECORD);
		query.append("WHERE er.\"userId\" = ? ");
		params.add(userId);

		if (startDate != null) {
			query.append("AND er.\"exerciseDate\" >= ? ");
			params.add(startDate);
		}
		if (endDate != null) {
			query.append("AND TRUNC(er.\"exerciseDate\") <= ? ");
			params.add(endDate);
		}
		query.append("ORDER BY er.\"exerciseDate\" DESC, er.\"exerciseRecordId\" DESC");

		jdbcUtil.setSqlAndParameters(query.toString(), params.toArray());

		List<ExerciseRecordDTO> list = new ArrayList<ExerciseRecordDTO>();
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

	/* 상세 조회 */
	public ExerciseRecordDTO findById(long recordId, String userId) {
		StringBuffer query = new StringBuffer();
		query.append(SELECT_RECORD);
		query.append("WHERE er.\"exerciseRecordId\" = ? AND er.\"userId\" = ?");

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

	/* 운동 기록 수정 - 성공 시 1 */
	public int update(ExerciseRecordDTO rec) {
		int result = 0;

		StringBuffer sql = new StringBuffer();
		sql.append("UPDATE \"ExerciseRecord\" SET ");
		sql.append("\"exerciseDate\" = ?, ");
		sql.append("\"duration\" = ?, ");
		sql.append("\"amount\" = ?, ");
		sql.append("\"memo\" = ? ");
		sql.append("WHERE \"exerciseRecordId\" = ? AND \"userId\" = ?");

		Object[] param = new Object[] { rec.getExerciseDate(), rec.getDuration(), rec.getAmount(),
				rec.getMemo(), rec.getExerciseRecordId(), rec.getUserId() };

		jdbcUtil.setSqlAndParameters(sql.toString(), param);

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

	/* 운동 기록 삭제 - 세트 먼저 지워야 됨 */
	public int delete(long recordId, String userId) {
		int result = 0;
		try {
			String setSql = "DELETE FROM \"PerformedSet\" WHERE \"exerciseRecordId\" IN "
					+ "(SELECT \"exerciseRecordId\" FROM \"ExerciseRecord\" WHERE \"exerciseRecordId\" = ? AND \"userId\" = ?)";
			jdbcUtil.setSqlAndParameters(setSql, new Object[] { recordId, userId });
			jdbcUtil.executeUpdate();

			String sql = "DELETE FROM \"ExerciseRecord\" WHERE \"exerciseRecordId\" = ? AND \"userId\" = ?";
			jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, userId });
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

	// 루틴 목록 (내가 만든거 + PT로 배정받은거)
	public List<RoutineDTO> findSelectableRoutines(String userId) {
		StringBuffer query = new StringBuffer();
		query.append("SELECT r.\"routineId\", r.\"routineName\" ");
		query.append("FROM \"Routine\" r ");
		query.append("WHERE r.\"creatorId\" = ? ");
		query.append("OR r.\"routineId\" IN (");
		query.append("    SELECT ri.\"routineId\" FROM \"RoutineItem\" ri ");
		query.append("    JOIN \"RoutineItemPlan\" rip ON rip.\"routineItemId\" = ri.\"routineItemId\" ");
		query.append("    JOIN \"PersonalTraining\" pt ON pt.\"personalTrainingId\" = rip.\"personalTrainingId\" ");
		query.append("    WHERE pt.\"memberId\" = ?) ");
		query.append("ORDER BY r.\"routineName\", r.\"routineId\"");

		jdbcUtil.setSqlAndParameters(query.toString(), new Object[] { userId, userId });

		List<RoutineDTO> list = new ArrayList<RoutineDTO>();
		try {
			ResultSet rs = jdbcUtil.executeQuery();
			while (rs.next()) {
				RoutineDTO routine = new RoutineDTO();
				routine.setRoutineId(rs.getInt("routineId"));
				routine.setRoutineName(rs.getString("routineName"));
				list.add(routine);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return list;
	}

	/*
	 * 상세 화면 루틴 운동 목록
	 * 부위는 쉼표로 붙여서 가져옴, 목표는 PT 배정 받은 경우만
	 */
	public List<RecordRoutineItemDTO> findRoutineItems(int routineId, String userId) {
		StringBuffer query = new StringBuffer();
		query.append("SELECT ri.\"routineItemId\", ri.\"sequence\", e.\"eName\", ");
		query.append("    (SELECT LISTAGG(bp.\"bName\", ',') WITHIN GROUP (ORDER BY bp.\"bodyPartId\") ");
		query.append("     FROM \"ExerciseTarget\" et JOIN \"BodyPart\" bp ON bp.\"bodyPartId\" = et.\"bodyPartId\" ");
		query.append("     WHERE et.\"exerciseId\" = ri.\"exerciseId\") AS \"bNames\", ");
		query.append("    rip.\"targetWeight\", rip.\"targetReps\", rip.\"targetSets\" ");
		query.append("FROM \"RoutineItem\" ri ");
		query.append("JOIN \"Exercise\" e ON e.\"exerciseId\" = ri.\"exerciseId\" ");
		query.append("LEFT JOIN \"RoutineItemPlan\" rip ON rip.\"routineItemId\" = ri.\"routineItemId\" ");
		query.append("    AND rip.\"personalTrainingId\" IN ");
		query.append("    (SELECT pt.\"personalTrainingId\" FROM \"PersonalTraining\" pt WHERE pt.\"memberId\" = ?) ");
		query.append("WHERE ri.\"routineId\" = ? ");
		query.append("ORDER BY ri.\"sequence\", ri.\"routineItemId\"");

		jdbcUtil.setSqlAndParameters(query.toString(), new Object[] { userId, routineId });

		List<RecordRoutineItemDTO> list = new ArrayList<RecordRoutineItemDTO>();
		try {
			ResultSet rs = jdbcUtil.executeQuery();
			while (rs.next()) {
				RecordRoutineItemDTO item = new RecordRoutineItemDTO();
				item.setRoutineItemId(rs.getInt("routineItemId"));
				item.setSequence(rs.getInt("sequence"));
				item.setExerciseName(rs.getString("eName"));

				String bNames = rs.getString("bNames");
				if (bNames == null) {
					item.setBodyPartList(new ArrayList<String>());
				} else {
					item.setBodyPartList(Arrays.asList(bNames.split(",")));
				}

				item.setTargetWeight(getNullableDouble(rs, "targetWeight"));
				item.setTargetReps(getNullableInteger(rs, "targetReps"));
				item.setTargetSets(getNullableInteger(rs, "targetSets"));
				list.add(item);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return list;
	}

	public List<PerformedSetDTO> findSets(long recordId, String userId) {
		StringBuffer query = new StringBuffer();
		query.append("SELECT ps.\"setIdx\", ps.\"exerciseRecordId\", ps.\"routineItemId\", ps.\"weight\", ps.\"reps\" ");
		query.append("FROM \"PerformedSet\" ps ");
		query.append("JOIN \"ExerciseRecord\" er ON er.\"exerciseRecordId\" = ps.\"exerciseRecordId\" ");
		query.append("WHERE ps.\"exerciseRecordId\" = ? AND er.\"userId\" = ? ");
		query.append("ORDER BY ps.\"routineItemId\", ps.\"setIdx\"");

		jdbcUtil.setSqlAndParameters(query.toString(), new Object[] { recordId, userId });

		List<PerformedSetDTO> list = new ArrayList<PerformedSetDTO>();
		try {
			ResultSet rs = jdbcUtil.executeQuery();
			while (rs.next()) {
				PerformedSetDTO set = new PerformedSetDTO();
				set.setSetIdx(rs.getInt("setIdx"));
				set.setExerciseRecordId(rs.getLong("exerciseRecordId"));
				set.setRoutineItemId(rs.getInt("routineItemId"));
				set.setWeight(getNullableDouble(rs, "weight"));
				set.setReps(getNullableInteger(rs, "reps"));
				list.add(set);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return list;
	}

	// 다음 세트 번호
	public int getNextSetIdx(long recordId, int routineItemId) {
		int result = 1;

		String query = "SELECT NVL(MAX(\"setIdx\"), 0) + 1 FROM \"PerformedSet\" "
				+ "WHERE \"exerciseRecordId\" = ? AND \"routineItemId\" = ?";

		jdbcUtil.setSqlAndParameters(query, new Object[] { recordId, routineItemId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			if (rs.next()) {
				result = rs.getInt(1);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return result;
	}

	// 세트 insert
	public int insertSet(PerformedSetDTO set) {
		int result = 0;

		StringBuffer sql = new StringBuffer();
		sql.append("INSERT INTO \"PerformedSet\" ");
		sql.append("(\"setIdx\", \"exerciseRecordId\", \"routineItemId\", \"weight\", \"reps\") ");
		sql.append("VALUES (?, ?, ?, ?, ?)");

		Object[] param = new Object[] { set.getSetIdx(), set.getExerciseRecordId(), set.getRoutineItemId(),
				set.getWeight(), set.getReps() };

		jdbcUtil.setSqlAndParameters(sql.toString(), param);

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

	public int deleteSet(long recordId, int routineItemId, int setIdx) {
		int result = 0;

		String sql = "DELETE FROM \"PerformedSet\" "
				+ "WHERE \"exerciseRecordId\" = ? AND \"routineItemId\" = ? AND \"setIdx\" = ?";

		jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, routineItemId, setIdx });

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

	private ExerciseRecordDTO toDTO(ResultSet rs) throws SQLException {
		ExerciseRecordDTO rec = new ExerciseRecordDTO();
		rec.setExerciseRecordId(rs.getLong("exerciseRecordId"));
		rec.setRoutineType(rs.getString("routineType"));
		rec.setRoutineName(rs.getString("routineName"));
		rec.setExerciseDate(rs.getDate("exerciseDate"));
		rec.setDuration(getNullableInteger(rs, "duration"));
		rec.setAmount(rs.getString("amount"));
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

	private Integer getNullableInteger(ResultSet rs, String column) throws SQLException {
		int value = rs.getInt(column);
		if (rs.wasNull()) {
			return null;
		}
		return value;
	}
}
