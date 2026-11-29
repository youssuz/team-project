package persistence.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import persistence.util.JDBCUtil;
import service.dto.ExerciseRecordDTO;
import service.dto.PerformedSetDTO;
import service.dto.RecordRoutineItemDTO;
import service.dto.RoutineDTO;

/**
 * 운동 기록(ExerciseRecord) DAO
 * - 팀 공통 JDBCUtil 사용
 * - 조회/수정/삭제는 userId 조건을 같이 걸어서 본인 기록만 건드리게 함
 */
public class ExerciseRecordDAO {
	private JDBCUtil jdbcUtil = null;

	// routineType(routineId)으로 Routine 테이블 조인해서 루틴 이름도 같이 가져옴
	// routineType이 문자열이라 TO_CHAR로 맞춰서 비교함 (숫자 아닌 값이 있어도 에러 안 남)
	private static final String SELECT_RECORD =
			"SELECT er.\"exerciseRecordId\", er.\"routineType\", r.\"routineName\", er.\"exerciseDate\", "
			+ "er.\"duration\", er.\"amount\", er.\"memo\", er.\"userId\" "
			+ "FROM \"ExerciseRecord\" er "
			+ "LEFT JOIN \"Routine\" r ON TO_CHAR(r.\"routineId\") = er.\"routineType\" ";

	// 기록 하나에 딸린 세트 전부 삭제 (본인 기록일 때만), 수정/삭제/세트 저장에서 같이 씀
	private static final String DELETE_SETS = "DELETE FROM \"PerformedSet\" WHERE \"exerciseRecordId\" IN "
			+ "(SELECT \"exerciseRecordId\" FROM \"ExerciseRecord\" "
			+ "WHERE \"exerciseRecordId\" = ? AND \"userId\" = ?)";

	public ExerciseRecordDAO() {
		jdbcUtil = new JDBCUtil();	// JDBCUtil 객체 생성
	}

	/* 운동 기록 등록 - 성공 시 1 */
	public int insert(ExerciseRecordDTO rec) throws SQLException {
		String sql = "INSERT INTO \"ExerciseRecord\" "
				+ "(\"exerciseRecordId\", \"routineType\", \"exerciseDate\", \"duration\", \"amount\", \"memo\", \"userId\") "
				+ "VALUES (\"comm_seq\".NEXTVAL, ?, ?, ?, ?, ?, ?)";
		Object[] param = new Object[] { rec.getRoutineType(), toSqlDate(rec.getExerciseDate()), rec.getDuration(),
				rec.getAmount(), rec.getMemo(), rec.getUserId() };
		jdbcUtil.setSqlAndParameters(sql, param);

		try {
			int result = jdbcUtil.executeUpdate();
			jdbcUtil.commit();
			return result;
		} catch (Exception ex) {
			rollback();
			throw new SQLException("운동 기록을 등록하지 못했습니다. " + ex.getMessage(), ex);
		} finally {
			jdbcUtil.close();	// resource 반환
		}
	}

	/* 운동 기록 목록 - startDate, endDate가 null이면 날짜 조건 없이 전체, 최신순 */
	public List<ExerciseRecordDTO> findRecords(String userId, Date startDate, Date endDate) throws SQLException {
		StringBuilder sql = new StringBuilder(SELECT_RECORD).append("WHERE er.\"userId\" = ? ");
		List<Object> param = new ArrayList<Object>();
		param.add(userId);
		if (startDate != null) {
			sql.append("AND er.\"exerciseDate\" >= ? ");
			param.add(toSqlDate(startDate));
		}
		if (endDate != null) {
			sql.append("AND er.\"exerciseDate\" < ? ");	// 종료일 다음날보다 작게 해서 종료일까지 포함되게
			param.add(nextDay(endDate));
		}
		sql.append("ORDER BY er.\"exerciseDate\" DESC, er.\"exerciseRecordId\" DESC");
		jdbcUtil.setSqlAndParameters(sql.toString(), param.toArray());

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			List<ExerciseRecordDTO> list = new ArrayList<ExerciseRecordDTO>();
			while (rs.next()) {
				list.add(toDTO(rs));
			}
			return list;
		} catch (Exception ex) {
			throw new SQLException("운동 기록 목록을 불러오지 못했습니다.", ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/* 기록 상세 조회 (본인 기록만, 없으면 null) */
	public ExerciseRecordDTO findById(long recordId, String userId) throws SQLException {
		String sql = SELECT_RECORD + "WHERE er.\"exerciseRecordId\" = ? AND er.\"userId\" = ?";
		jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, userId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			if (rs.next()) {
				return toDTO(rs);
			}
			return null;
		} catch (Exception ex) {
			throw new SQLException("운동 기록을 불러오지 못했습니다.", ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/*
	 * 운동 기록 수정 - 본인 기록만 수정됨, 성공 시 1
	 * clearSets가 true면(루틴 바꾼 경우) 예전 루틴 기준으로 저장된 세트도 같이 지움
	 */
	public int update(ExerciseRecordDTO rec, boolean clearSets) throws SQLException {
		try {
			if (clearSets) {
				jdbcUtil.setSqlAndParameters(DELETE_SETS, new Object[] { rec.getExerciseRecordId(), rec.getUserId() });
				jdbcUtil.executeUpdate();
			}

			String sql = "UPDATE \"ExerciseRecord\" "
					+ "SET \"routineType\" = ?, \"exerciseDate\" = ?, \"duration\" = ?, \"amount\" = ?, \"memo\" = ? "
					+ "WHERE \"exerciseRecordId\" = ? AND \"userId\" = ?";
			Object[] param = new Object[] { rec.getRoutineType(), toSqlDate(rec.getExerciseDate()), rec.getDuration(),
					rec.getAmount(), rec.getMemo(), rec.getExerciseRecordId(), rec.getUserId() };
			jdbcUtil.setSqlAndParameters(sql, param);
			int result = jdbcUtil.executeUpdate();

			jdbcUtil.commit();	// 세트 삭제랑 수정 한번에 commit
			return result;
		} catch (Exception ex) {
			rollback();
			throw new SQLException("운동 기록을 수정하지 못했습니다. " + ex.getMessage(), ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/* 운동 기록 삭제 - PerformedSet이 FK로 걸려있어서 그거 먼저 지우고 삭제, 성공 시 1 */
	public int delete(long recordId, String userId) throws SQLException {
		try {
			jdbcUtil.setSqlAndParameters(DELETE_SETS, new Object[] { recordId, userId });
			jdbcUtil.executeUpdate();

			String sql = "DELETE FROM \"ExerciseRecord\" WHERE \"exerciseRecordId\" = ? AND \"userId\" = ?";
			jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, userId });
			int result = jdbcUtil.executeUpdate();

			jdbcUtil.commit();	// DELETE 두 개 한번에 commit
			return result;
		} catch (Exception ex) {
			rollback();
			throw new SQLException("운동 기록을 삭제하지 못했습니다. " + ex.getMessage(), ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/* 루틴 드롭다운 목록 - 내가 만든 루틴(트레이너) + PT로 배정받은 루틴(회원), 이름순 */
	public List<RoutineDTO> findSelectableRoutines(String userId) throws SQLException {
		String sql = "SELECT r.\"routineId\", r.\"routineName\" FROM \"Routine\" r "
				+ "WHERE r.\"creatorId\" = ? "
				+ "OR r.\"routineId\" IN ("
				+ "SELECT ri.\"routineId\" FROM \"RoutineItem\" ri "
				+ "JOIN \"RoutineItemPlan\" rip ON rip.\"routineItemId\" = ri.\"routineItemId\" "
				+ "JOIN \"PersonalTraining\" pt ON pt.\"personalTrainingId\" = rip.\"personalTrainingId\" "
				+ "WHERE pt.\"memberId\" = ?) "
				+ "ORDER BY r.\"routineName\", r.\"routineId\"";
		jdbcUtil.setSqlAndParameters(sql, new Object[] { userId, userId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			List<RoutineDTO> list = new ArrayList<RoutineDTO>();
			while (rs.next()) {
				RoutineDTO routine = new RoutineDTO();
				routine.setRoutineId(rs.getInt("routineId"));
				routine.setRoutineName(rs.getString("routineName"));
				list.add(routine);
			}
			return list;
		} catch (Exception ex) {
			throw new SQLException("루틴 목록을 불러오지 못했습니다.", ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/*
	 * 상세 화면에 띄울 루틴 운동 목록 (운동 이름, 부위, 목표)
	 * - 부위는 ExerciseTarget + BodyPart에서 쉼표로 이어 붙여 가져옴 (실제 DB 컬럼 이름은 bName)
	 * - 목표는 이 회원이 PT로 배정받은 RoutineItemPlan에서 가져옴, 배정 없으면 null
	 */
	public List<RecordRoutineItemDTO> findRoutineItems(int routineId, String userId) throws SQLException {
		String sql = "SELECT ri.\"routineItemId\", ri.\"sequence\", e.\"eName\", "
				+ "(SELECT LISTAGG(bp.\"bName\", ',') WITHIN GROUP (ORDER BY bp.\"bodyPartId\") "
				+ " FROM \"ExerciseTarget\" et JOIN \"BodyPart\" bp ON bp.\"bodyPartId\" = et.\"bodyPartId\" "
				+ " WHERE et.\"exerciseId\" = ri.\"exerciseId\") AS \"bNames\", "
				+ "rip.\"targetWeight\", rip.\"targetReps\", rip.\"targetSets\" "
				+ "FROM \"RoutineItem\" ri "
				+ "JOIN \"Exercise\" e ON e.\"exerciseId\" = ri.\"exerciseId\" "
				+ "LEFT JOIN \"RoutineItemPlan\" rip ON rip.\"routineItemId\" = ri.\"routineItemId\" "
				+ " AND rip.\"personalTrainingId\" IN "
				+ " (SELECT pt.\"personalTrainingId\" FROM \"PersonalTraining\" pt WHERE pt.\"memberId\" = ?) "
				+ "WHERE ri.\"routineId\" = ? "
				+ "ORDER BY ri.\"sequence\", ri.\"routineItemId\"";
		jdbcUtil.setSqlAndParameters(sql, new Object[] { userId, routineId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			List<RecordRoutineItemDTO> list = new ArrayList<RecordRoutineItemDTO>();
			while (rs.next()) {
				RecordRoutineItemDTO item = new RecordRoutineItemDTO();
				item.setRoutineItemId(rs.getInt("routineItemId"));
				item.setSequence(rs.getInt("sequence"));
				item.setExerciseName(rs.getString("eName"));
				String bNames = rs.getString("bNames");
				item.setBodyPartList(bNames == null ? new ArrayList<String>() : Arrays.asList(bNames.split(",")));
				double weight = rs.getDouble("targetWeight");
				item.setTargetWeight(rs.wasNull() ? null : weight);
				int reps = rs.getInt("targetReps");
				item.setTargetReps(rs.wasNull() ? null : reps);
				int sets = rs.getInt("targetSets");
				item.setTargetSets(rs.wasNull() ? null : sets);
				list.add(item);
			}
			return list;
		} catch (Exception ex) {
			throw new SQLException("루틴 정보를 불러오지 못했습니다.", ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/* 실제로 한 세트 목록 (본인 기록만), 운동별 → 세트 순서 */
	public List<PerformedSetDTO> findSets(long recordId, String userId) throws SQLException {
		String sql = "SELECT ps.\"setIdx\", ps.\"exerciseRecordId\", ps.\"routineItemId\", ps.\"weight\", ps.\"reps\" "
				+ "FROM \"PerformedSet\" ps "
				+ "JOIN \"ExerciseRecord\" er ON er.\"exerciseRecordId\" = ps.\"exerciseRecordId\" "
				+ "WHERE ps.\"exerciseRecordId\" = ? AND er.\"userId\" = ? "
				+ "ORDER BY ps.\"routineItemId\", ps.\"setIdx\"";
		jdbcUtil.setSqlAndParameters(sql, new Object[] { recordId, userId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			List<PerformedSetDTO> list = new ArrayList<PerformedSetDTO>();
			while (rs.next()) {
				PerformedSetDTO set = new PerformedSetDTO();
				set.setSetIdx(rs.getInt("setIdx"));
				set.setExerciseRecordId(rs.getLong("exerciseRecordId"));
				set.setRoutineItemId(rs.getInt("routineItemId"));
				double weight = rs.getDouble("weight");
				set.setWeight(rs.wasNull() ? null : weight);
				int reps = rs.getInt("reps");
				set.setReps(rs.wasNull() ? null : reps);
				list.add(set);
			}
			return list;
		} catch (Exception ex) {
			throw new SQLException("세트 기록을 불러오지 못했습니다.", ex);
		} finally {
			jdbcUtil.close();
		}
	}

	/*
	 * 세트 저장 - 기존 세트 다 지우고 새로 넣음 (화면에서 세트 추가/삭제한 걸 그대로 반영하려고)
	 * 중간에 하나라도 실패하면 전부 rollback
	 */
	public int replaceSets(long recordId, String userId, List<PerformedSetDTO> sets) throws SQLException {
		try {
			jdbcUtil.setSqlAndParameters(DELETE_SETS, new Object[] { recordId, userId });
			jdbcUtil.executeUpdate();

			String sql = "INSERT INTO \"PerformedSet\" (\"setIdx\", \"exerciseRecordId\", \"routineItemId\", \"weight\", \"reps\") "
					+ "VALUES (?, ?, ?, ?, ?)";
			int count = 0;
			for (PerformedSetDTO set : sets) {
				jdbcUtil.setSqlAndParameters(sql, new Object[] { set.getSetIdx(), recordId,
						set.getRoutineItemId(), set.getWeight(), set.getReps() });
				count += jdbcUtil.executeUpdate();
			}

			jdbcUtil.commit();	// 삭제 + insert 한번에 commit
			return count;
		} catch (Exception ex) {
			rollback();
			throw new SQLException("세트 기록을 저장하지 못했습니다. " + ex.getMessage(), ex);
		} finally {
			jdbcUtil.close();
		}
	}

	// ResultSet 한 행을 DTO로 옮김
	private ExerciseRecordDTO toDTO(ResultSet rs) throws SQLException {
		ExerciseRecordDTO rec = new ExerciseRecordDTO();
		rec.setExerciseRecordId(rs.getLong("exerciseRecordId"));
		rec.setRoutineType(rs.getString("routineType"));
		rec.setRoutineName(rs.getString("routineName"));
		rec.setExerciseDate(rs.getDate("exerciseDate"));
		int duration = rs.getInt("duration");
		rec.setDuration(rs.wasNull() ? null : duration);
		rec.setAmount(rs.getString("amount"));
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

	private static java.sql.Date nextDay(Date date) {
		return java.sql.Date.valueOf(toSqlDate(date).toLocalDate().plusDays(1));
	}
}
