package controller.exerciseRecord;

import controller.Controller;
import controller.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.ExerciseRecordManager;
import service.RecordNotFoundException;

public class DeleteExerciseSetController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		if (!request.getMethod().equals("POST")) {
			return "redirect:/exerciseRecord/list";
		}
		String userId = UserSessionUtils.getLoginUserId(session);

		long recordId;
		try {
			recordId = Long.parseLong(request.getParameter("recordId"));
		} catch (NumberFormatException e) {
			return "redirect:/exerciseRecord/list";
		}

		try {
			int routineItemId = Integer.parseInt(request.getParameter("routineItemId"));
			int setIdx = Integer.parseInt(request.getParameter("setIdx"));

			ExerciseRecordManager manager = ExerciseRecordManager.getInstance();
			manager.removePerformedSet(recordId, userId, routineItemId, setIdx);
		} catch (RecordNotFoundException e) {
			return "redirect:/exerciseRecord/list";
		} catch (NumberFormatException e) {
			// 그냥 상세 화면으로
		}
		return "redirect:/exerciseRecord/detail?recordId=" + recordId;
	}
}
