package model.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import model.dao.jdbc.BodyRecordDAO;
import model.dao.jdbc.RecommendDAO;
import model.dto.BodyPartCountDTO;
import model.dto.BodyRecordDTO;
import model.dto.ExerciseCandidateDTO;
import model.dto.RecommendResultDTO;

/*
 * 루틴 추천 알고리즘 (R34, R35, R36)
 *
 * [후보 점수] 모든 요소는 0~1로 정규화
 *   score = w1·부위부족도 + w2·경과일 + w3·친숙도 + w4·복합운동 + w5·트레이너지도 + w6·난수
 *   - 부위부족도 	: 1 - (최근 periodDays일 그 부위 수행 횟수 / 최대 횟수)  (복합운동은 자극 부위 평균)
 *   - 경과일		: min(1, (오늘 - 마지막 수행일) / periodDays), 한 번도 안 했으면 1
 *   - 친숙도		: log(1 + 누적 수행 횟수) / log(1 + 최대 누적 횟수)
 *   - 복합운동	: ExerciseTarget 행이 2개 이상이면 1
 *   - 트레이너	: PT 계획(RoutineItemPlan)에 들어간 적 있는 운동이면 1 (PT회원만 가중치 > 0)
 *   - 난수		: 0~1, 가중치를 작게 해서 비슷한 점수끼리만 순서가 바뀜
 *
 * [회원 유형별 차이]
 *   - 일반회원 	: 친숙도 가중치 높음, 새 운동은 루틴당 1개까지
 *   - PT회원	 	: 트레이너 지도 운동 가산점, 새 운동은 루틴당 2개까지
 *
 * [선택] 점수 높은 순으로 훑되, 아래 제약을 지키며 exerciseCount개를 채움
 *   1차: 오늘·어제 한 부위 제외 + 새 운동 개수 제한 + 부위당 최대 PER_PART개
 *   2차: 부위당 제한 해제 → 3차: 새 운동 제한 해제(기록 적은 회원) → 4차: 휴식 부위 제외 해제
 *   최종 순서는 복합운동 먼저, 그다음 점수 순
 *
 * 기간 내 운동 기록이 없으면 noRecord = true, 최근 신체 기록이 있으면 참고 문구를 붙임 (R36)
*/

public class RecommendManager {
	private static RecommendManager instance = new RecommendManager();
	private RecommendDAO recommendDAO;
	private BodyRecordDAO bodyRecordDAO;

	public static final int DEFAULT_PERIOD_DAYS = 14;
	public static final int DEFAULT_EXERCISE_COUNT = 5;

	private static final int RECENT_DAYS = 1;   // 오늘·어제 한 부위 제외 (≈48시간)
	private static final int PER_PART = 2;      // 한 부위 최대 운동 수
	private static final int NO_LIMIT = Integer.MAX_VALUE;

	// 가중치 순서: {부위부족, 경과일, 친숙도, 복합, 트레이너, 무작위}
	private static final double[] W_GENERAL = { 0.30, 0.30, 0.25, 0.15, 0.00, 0.05 };
	private static final double[] W_PT      = { 0.30, 0.30, 0.10, 0.15, 0.25, 0.05 };
	private static final int MAX_NEW_GENERAL = 1;
	private static final int MAX_NEW_PT = 2;

	private Random random = new Random();
	
	private RecommendManager() {
		recommendDAO = new RecommendDAO();
		bodyRecordDAO = new BodyRecordDAO();
	}

	public static RecommendManager getInstance() {
		return instance;
	}

	public RecommendResultDTO recommendRoutine(String userId, int periodDays, int exerciseCount) {
		if (periodDays < 1 || periodDays > 365) {
			periodDays = DEFAULT_PERIOD_DAYS;
		}
		if (exerciseCount < 1 || exerciseCount > 10) {
			exerciseCount = DEFAULT_EXERCISE_COUNT;
		}

		RecommendResultDTO result = new RecommendResultDTO();
		result.setPeriodDays(periodDays);
		result.setNoRecord(recommendDAO.countRecentRecords(userId, periodDays) == 0);

		// 회원 유형 (일반 / PT)
		boolean pt = recommendDAO.isActivePtMember(userId);
		double[] w = pt ? W_PT : W_GENERAL;
		int maxNew = pt ? MAX_NEW_PT : MAX_NEW_GENERAL;
		result.setPtMember(pt);

		// 부위별 수행 횟수 → 부위부족도 재료
		List<BodyPartCountDTO> counts = recommendDAO.getBodyPartCounts(userId, periodDays);
		result.setBodyPartCounts(counts);
		Map<Integer, Integer> partCnt = new HashMap<Integer, Integer>();
		int maxPartCnt = 0;
		for (BodyPartCountDTO p : counts) {
			partCnt.put(p.getBodyPartId(), p.getCount());
			maxPartCnt = Math.max(maxPartCnt, p.getCount());
		}

		// 오늘·어제 한 부위, 전체 후보
		Set<Integer> resting = recommendDAO.getRecentBodyPartIds(userId, RECENT_DAYS);
		List<ExerciseCandidateDTO> cands = recommendDAO.getAllCandidates(userId);

		int maxDone = 0;
		for (ExerciseCandidateDTO c : cands) {
			maxDone = Math.max(maxDone, c.getDoneCount());
		}

		// 1) 후보마다 점수 계산
		LocalDate today = LocalDate.now();
		for (ExerciseCandidateDTO c : cands) {
			double partNeed = 0;
			for (int pid : c.getPartIds()) {
				int cnt = partCnt.getOrDefault(pid, 0);
				partNeed += (maxPartCnt == 0) ? 1.0 : 1.0 - (double) cnt / maxPartCnt;
			}
			partNeed /= c.getPartIds().size();

			double elapsed = 1.0;
			if (c.getLastDate() != null) {
				long days = ChronoUnit.DAYS.between(c.getLastDate().toLocalDate(), today);
				elapsed = Math.min(1.0, (double) days / periodDays);
			}
			double familiar = (maxDone == 0) ? 0 : Math.log1p(c.getDoneCount()) / Math.log1p(maxDone);
			double compound = c.isCompound() ? 1 : 0;
			double trainer = c.isTrainerTaught() ? 1 : 0;

			c.setScore(w[0] * partNeed + w[1] * elapsed + w[2] * familiar
					 + w[3] * compound + w[4] * trainer + w[5] * random.nextDouble());
		}
		cands.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

		// 2) 제약 조건을 단계적으로 풀면서 상위 K개 선택
		List<ExerciseCandidateDTO> picked = new ArrayList<ExerciseCandidateDTO>();
		Map<Integer, Integer> partUsed = new HashMap<Integer, Integer>();
		select(cands, exerciseCount, resting, maxNew, PER_PART, picked, partUsed);   // 모든 규칙
		select(cands, exerciseCount, resting, maxNew, NO_LIMIT, picked, partUsed);   // 부위당 제한 해제
		select(cands, exerciseCount, resting, NO_LIMIT, NO_LIMIT, picked, partUsed); // 새 운동 제한 해제
		if (picked.size() < exerciseCount) {
			result.setRestRelaxed(true);                                             // 휴식 부위 포함 안내용
			select(cands, exerciseCount, null, NO_LIMIT, NO_LIMIT, picked, partUsed);
		}

		// 3) 복합운동 먼저, 그다음 점수 순
		picked.sort((a, b) -> a.isCompound() != b.isCompound()
				? (a.isCompound() ? -1 : 1) : Double.compare(b.getScore(), a.getScore()));
		result.setRecommendedExercises(picked);

		// 신체 기록 참고 (R36)
		BodyRecordDTO latest = bodyRecordDAO.getLatestBodyRecord(userId);
		result.setLatestBodyRecord(latest);
		result.setBodyNote(makeBodyNote(latest));

		return result;
	}

	private void select(List<ExerciseCandidateDTO> sorted, int k, Set<Integer> resting, int maxNew, int perPart,
			List<ExerciseCandidateDTO> picked, Map<Integer, Integer> partUsed) {
		int newCount = 0;
		for (ExerciseCandidateDTO p : picked) {
			if (p.isNew()) newCount++;
		}

		for (ExerciseCandidateDTO c : sorted) {
			if (picked.size() >= k) return;
			if (picked.contains(c)) continue;
			if (resting != null && hitsAny(c, resting)) continue;   // 오늘·어제 한 부위
			if (c.isNew() && newCount >= maxNew) continue;          // 새 운동 개수 제한
			if (overPartCap(c, partUsed, perPart)) continue;        // 부위 쏠림 방지

			picked.add(c);
			if (c.isNew()) newCount++;
			for (int pid : c.getPartIds()) {
				partUsed.merge(pid, 1, Integer::sum);
			}
		}
	}
	
	private boolean hitsAny(ExerciseCandidateDTO c, Set<Integer> parts) {
		for (int pid : c.getPartIds()) {
			if (parts.contains(pid)) return true;
		}
		return false;
	}
	
	private boolean overPartCap(ExerciseCandidateDTO c, Map<Integer, Integer> used, int cap) {
		for (int pid : c.getPartIds()) {
			if (used.getOrDefault(pid, 0) >= cap) return true;
		}
		return false;
	}

	private String makeBodyNote(BodyRecordDTO latest) {
		if (latest == null) {
			return "신체 기록을 등록하면 추천에 참고할 수 있어요.";
		}
		Double fat = latest.getBodyFatRate();
		if (fat != null && fat >= 30) {
			return "최근 체지방률이 " + fat + "%예요. 추천 루틴 뒤에 유산소 운동을 함께 하는 것을 권장해요.";
		}
		return null;
	}
}