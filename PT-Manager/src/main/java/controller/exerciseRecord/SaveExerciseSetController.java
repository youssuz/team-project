package controller.exerciseRecord;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.PerformedSetDTO;
import model.service.ExerciseRecordManager;
import model.service.exception.RecordNotFoundException;
/*
 * 실제로 한 세트 저장 - POST /exerciseRecord/sets
 * 상세 화면 폼에서 운동마다 weight_{routineItemId}, reps_{routineItemId}가 세트 수만큼 넘어옴
 * 저장하고 다시 상세 화면으로, 실패하면 메시지를 세션에 잠깐 넣어두고 상세 화면에서 띄움
 */
public class SaveExerciseSetController implements Controller {
	private static final Logger log = LoggerFactory.getLogger(SaveExerciseSetController.class);

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		if (!request.getMethod().equals("POST")) {	// 주소창으로 들어온 경우(GET)는 저장 안 함
			return "redirect:/exerciseRecord/list";
		}
		request.setCharacterEncoding("UTF-8");	// 한글 깨짐 방지
		String userId = UserSessionUtils.getLoginUserId(session);

		long recordId;
		try {
			recordId = RecordParamUtils.toId(request.getParameter("recordId"));
		} catch (IllegalArgumentException e) {
			return "redirect:/exerciseRecord/list";
		}
		String detail = "redirect:/exerciseRecord/detail?recordId=" + recordId;

		try {
			List<PerformedSetDTO> sets = fromRequest(request, recordId);
			log.debug("세트 저장 요청: recordId={}, 세트 {}개", recordId, sets.size());
			ExerciseRecordManager.getInstance().savePerformedSets(recordId, userId, sets);
			session.setAttribute("setSaved", true);	// 상세 화면에서 "저장했습니다" 한 번 보여주고 지움
		} catch (RecordNotFoundException e) {
			return "redirect:/exerciseRecord/list";	// 없는 기록이거나 남의 기록
		} catch (Exception e) {
			log.debug("세트 저장 실패: {}", e.getMessage());
			session.setAttribute("setSaveError", e.getMessage());	// 상세 화면에서 꺼내서 보여주고 지움
		}
		return detail;
	}

	// 폼 값으로 세트 목록 만들기, 무게/횟수 둘 다 비어 있는 줄은 건너뜀
	private static List<PerformedSetDTO> fromRequest(HttpServletRequest request, long recordId) {
		List<PerformedSetDTO> sets = new ArrayList<PerformedSetDTO>();
		String[] itemIds = request.getParameterValues("itemId");
		if (itemIds == null) return sets;

		for (int n = 0; n < itemIds.length; n++) {
			int itemId;
			try {
				itemId = Integer.parseInt(itemIds[n]);
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("운동 정보가 올바르지 않습니다.");
			}
			String[] weights = request.getParameterValues("weight_" + itemId);
			String[] reps = request.getParameterValues("reps_" + itemId);
			if (weights == null || reps == null) continue;

			int setIdx = 0;
			for (int i = 0; i < weights.length && i < reps.length; i++) {
				String w = RecordParamUtils.trimToNull(weights[i]);
				String r = RecordParamUtils.trimToNull(reps[i]);
				if (w == null && r == null) continue;	// 빈 줄
				String label = (n + 1) + "번째 운동 " + (i + 1) + "세트";
				if (w == null || r == null) {
					throw new IllegalArgumentException(label + "의 무게와 횟수를 둘 다 입력하세요.");
				}
				setIdx++;
				if (setIdx > 30) {
					throw new IllegalArgumentException("한 운동에 세트는 30개까지만 입력할 수 있습니다.");
				}
				sets.add(new PerformedSetDTO(setIdx, recordId, itemId,
						RecordParamUtils.toDouble(w, label + " 무게", 1, 500),
						RecordParamUtils.toInteger(r, label + " 횟수", 1, 200)));
			}
		}
		return sets;
	}
}