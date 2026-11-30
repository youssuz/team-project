package controller.exerciseRecord;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ExerciseRecordManager;
import model.service.exception.RecordNotFoundException;

/* 운동 기록 삭제 - POST /exerciseRecord/delete, 삭제하고 목록으로 이동 */
public class DeleteExerciseRecordController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		if (!request.getMethod().equals("POST")) {	// 주소창으로 들어온 경우(GET)는 삭제 안 함
			return "redirect:/exerciseRecord/list";
		}
		String userId = UserSessionUtils.getLoginUserId(session);

		try {
			long recordId = RecordParamUtils.toId(request.getParameter("recordId"));
			ExerciseRecordManager.getInstance().deleteExerciseRecord(recordId, userId);
		} catch (RecordNotFoundException | IllegalArgumentException e) {
			// 이미 지워졌거나 남의 기록이면 그냥 목록으로
		}
		return "redirect:/exerciseRecord/list";
	}
}