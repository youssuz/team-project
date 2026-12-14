package model.dao.jdbc;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import model.dto.BodyPartCountDTO;
import model.dto.ExerciseCandidateDTO;

/*
 * 추천 흐름 (RecommendManager에서 조합):
 *   1. isActivePtMember()     → 일반/PT 회원 구분 (가중치·새 운동 허용 개수가 다름)
 *   2. getBodyPartCounts()    → 최근 N일 부위별 수행 횟수 (부위부족도)
 *   3. getRecentBodyPartIds() → 오늘·어제 한 부위 (후보 제외)
 *   4. getAllCandidates()     → 전체 운동 + 경과일/친숙도/복합 여부/트레이너 지도 여부
 *   5. Manager에서 후보마다 점수 → 제약 조건 지키며 상위 K개 선택
*/

public class RecommendDAO {
	private JDBCUtil jdbcUtil = null; // JDBCUtil 필드 선언

	public RecommendDAO() { // 생성자
		jdbcUtil = new JDBCUtil(); // JDBCUtil 객체 생성
	}

	/* 
	 * 회원이 실제로 수행한 (운동기록ID, 운동ID, 날짜) 목록 - 서브쿼리로 재사용
	 * 세트 수 중복으로 세지 않되 운동 종목 몇 번 했는지 셀 수 있게. 예: 벤치1, 딥스1하면 가슴 2 한거로 침
	 */
	private static final String PERFORMED_EXERCISES =
			"SELECT DISTINCT er.\"exerciseRecordId\", ri.\"exerciseId\", er.\"exerciseDate\" "
			+ "FROM \"ExerciseRecord\" er "
			+ "JOIN \"PerformedSet\" ps ON er.\"exerciseRecordId\" = ps.\"exerciseRecordId\" "
			+ "JOIN \"RoutineItem\" ri ON ps.\"routineItemId\" = ri.\"routineItemId\" "
			+ "WHERE er.\"userId\" = ? ";

	/*
	 * 최근 periodDays일 동안 부위별 운동 수행 횟수 (R34)
	 * - BodyPart 기준 LEFT JOIN이라 한 번도 안 한 부위도 count = 0으로 포함됨
	 * - 수행 횟수 적은 순 정렬 → 앞쪽이 추천 우선 부위
	 * - 한 운동이 여러 부위를 자극하면(ExerciseTarget 여러 행) 각 부위에 1회씩 집계
	 * - 같은 날 같은 운동을 여러 세트 해도 (운동기록, 운동) 기준 1회로 셈
	 */
	public List<BodyPartCountDTO> getBodyPartCounts(String memberId, int periodDays) {
		List<BodyPartCountDTO> list = new ArrayList<BodyPartCountDTO>();

		StringBuffer query = new StringBuffer();
		query.append("SELECT bp.\"bodyPartId\", bp.\"bName\", COUNT(p.\"exerciseRecordId\") AS \"cnt\" ");
		query.append("FROM \"BodyPart\" bp ");
		query.append("LEFT JOIN \"ExerciseTarget\" et ON bp.\"bodyPartId\" = et.\"bodyPartId\" ");
		query.append("LEFT JOIN (" + PERFORMED_EXERCISES);
		query.append("           AND er.\"exerciseDate\" >= TRUNC(SYSDATE) - ?) p ");
		query.append("       ON et.\"exerciseId\" = p.\"exerciseId\" ");
		query.append("GROUP BY bp.\"bodyPartId\", bp.\"bName\" ");
		query.append("ORDER BY \"cnt\" ASC, bp.\"bodyPartId\" ASC");

		jdbcUtil.setSqlAndParameters(query.toString(), new Object[] { memberId, periodDays });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			while (rs.next()) {
				list.add(new BodyPartCountDTO(rs.getInt("bodyPartId"), rs.getString("bName"), rs.getInt("cnt")));
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return list;
	}

	/*
	 * 추천 후보 전체 (운동 1개 = 1행) + 점수 계산용 특징값
	 * - targetCount  : ExerciseTarget 행 수 (2 이상 → 복합운동)
	 * - partIds/bName: 자극 부위 id 목록 "1,4" / 이름 "가슴·삼두" (복합운동은 부위가 여러 개)
	 * - lastDate, doneCount : 마지막 수행일, 누적 수행 횟수 (기간 제한 없음, 같은 기록 안 여러 세트는 1회)
	 * - trainerTaught: 이 회원의 PT 계획(RoutineItemPlan)에 들어간 적 있는 운동이면 1
	 */
	public List<ExerciseCandidateDTO> getAllCandidates(String memberId) {
		List<ExerciseCandidateDTO> list = new ArrayList<ExerciseCandidateDTO>();

		StringBuffer query = new StringBuffer();
		query.append("SELECT e.\"exerciseId\", e.\"eName\", t.\"targetCount\", t.\"bodyPartId\", t.\"partIds\", t.\"bName\", ");
		query.append("       h.\"lastDate\", NVL(h.\"doneCount\", 0) AS \"doneCount\", ");
		query.append("       CASE WHEN tp.\"exerciseId\" IS NULL THEN 0 ELSE 1 END AS \"trainerTaught\" ");
		query.append("FROM \"Exercise\" e ");
		// 운동별 자극 부위 (복합운동 판별)
		query.append("JOIN (SELECT et.\"exerciseId\", COUNT(*) AS \"targetCount\", MIN(et.\"bodyPartId\") AS \"bodyPartId\", ");
		query.append("             LISTAGG(et.\"bodyPartId\", ',') WITHIN GROUP (ORDER BY et.\"bodyPartId\") AS \"partIds\", ");
		query.append("             LISTAGG(bp.\"bName\", '·') WITHIN GROUP (ORDER BY et.\"bodyPartId\") AS \"bName\" ");
		query.append("      FROM \"ExerciseTarget\" et JOIN \"BodyPart\" bp ON et.\"bodyPartId\" = bp.\"bodyPartId\" ");
		query.append("      GROUP BY et.\"exerciseId\") t ON e.\"exerciseId\" = t.\"exerciseId\" ");
		// 경과일 + 친숙도
		query.append("LEFT JOIN (SELECT p.\"exerciseId\", MAX(p.\"exerciseDate\") AS \"lastDate\", COUNT(*) AS \"doneCount\" ");
		query.append("           FROM (" + PERFORMED_EXERCISES + ") p ");
		query.append("           GROUP BY p.\"exerciseId\") h ON e.\"exerciseId\" = h.\"exerciseId\" ");
		// 트레이너가 PT 계획에 넣어 준 운동
		query.append("LEFT JOIN (SELECT DISTINCT ri.\"exerciseId\" ");
		query.append("           FROM \"RoutineItemPlan\" rip ");
		query.append("           JOIN \"RoutineItem\" ri ON rip.\"routineItemId\" = ri.\"routineItemId\" ");
		query.append("           JOIN \"PersonalTraining\" pt ON rip.\"personalTrainingId\" = pt.\"personalTrainingId\" ");
		query.append("           WHERE pt.\"memberId\" = ?) tp ON e.\"exerciseId\" = tp.\"exerciseId\" ");
		query.append("ORDER BY e.\"exerciseId\"");

		jdbcUtil.setSqlAndParameters(query.toString(), new Object[] { memberId, memberId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			while (rs.next()) {
				ExerciseCandidateDTO c = new ExerciseCandidateDTO(rs.getInt("exerciseId"), rs.getString("eName"),
						rs.getInt("bodyPartId"), rs.getString("bName"), rs.getDate("lastDate"));
				c.setTargetCount(rs.getInt("targetCount"));
				c.setDoneCount(rs.getInt("doneCount"));
				c.setTrainerTaught(rs.getInt("trainerTaught") == 1);
				List<Integer> partIds = new ArrayList<Integer>();
				for (String id : rs.getString("partIds").split(",")) {
					partIds.add(Integer.valueOf(id.trim()));
				}
				c.setPartIds(partIds);
				list.add(c);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return list;
	}

	/*
	 * 최근 recentDays일 안에 자극한 부위 id (휴식 필요 → 추천 후보에서 제외)
	 * - recentDays = 1 → 오늘·어제 (exerciseDate가 날짜 단위로 저장되므로 '48시간' 대신 이렇게 계산)
	 */
	public Set<Integer> getRecentBodyPartIds(String memberId, int recentDays) {
		Set<Integer> set = new HashSet<Integer>();

		String query = "SELECT DISTINCT et.\"bodyPartId\" "
				+ "FROM (" + PERFORMED_EXERCISES + " AND er.\"exerciseDate\" >= TRUNC(SYSDATE) - ?) p "
				+ "JOIN \"ExerciseTarget\" et ON p.\"exerciseId\" = et.\"exerciseId\"";

		jdbcUtil.setSqlAndParameters(query, new Object[] { memberId, recentDays });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			while (rs.next()) {
				set.add(rs.getInt("bodyPartId"));
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return set;
	}

	/* 현재 유효한 PT 계약이 있는지 (PtContractDetail 뷰의 ACTIVE 판정과 같은 기준) */
	public boolean isActivePtMember(String memberId) {
		boolean result = false;

		String query = "SELECT COUNT(*) FROM \"PtContractDetail\" WHERE \"memberId\" = ? AND \"status\" = 'ACTIVE'";
		jdbcUtil.setSqlAndParameters(query, new Object[] { memberId });

		try {
			ResultSet rs = jdbcUtil.executeQuery();
			if (rs.next()) {
				result = rs.getInt(1) > 0;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			jdbcUtil.close();
		}
		return result;
	}

	/* 기간 내 운동 기록이 하나라도 있는지 (0이면 "기록 없음" → 기본 추천 루틴 제공) */
	public int countRecentRecords(String memberId, int periodDays) {
		int result = 0;

		String query = "SELECT COUNT(*) FROM \"ExerciseRecord\" "
				+ "WHERE \"userId\" = ? AND \"exerciseDate\" >= TRUNC(SYSDATE) - ?";

		jdbcUtil.setSqlAndParameters(query, new Object[] { memberId, periodDays });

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
}