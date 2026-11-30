package controller.exerciseRecord;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ExerciseRecordManager;
import model.service.exception.RecordNotFoundException;

/* 운동 기록 삭제 */
public class DeleteExerciseRecordController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}

		if (!request.getMethod().equals("POST")) {	// GET이면 삭제 안함
			return "redirect:/exerciseRecord/list";
		}
		String userId = UserSessionUtils.getLoginUserId(session);

		try {
			long recordId = Long.parseLong(request.getParameter("recordId"));
			ExerciseRecordManager manager = ExerciseRecordManager.getInstance();
			manager.deleteExerciseRecord(recordId, userId);
		} catch (RecordNotFoundException e) {
			// 없는 기록이면 그냥 목록으로
		} catch (NumberFormatException e) {
		}
		return "redirect:/exerciseRecord/list";
	}
}
