package controller.dietRecord;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.DietRecordManager;
import model.service.exception.RecordNotFoundException;

/* 식단 기록 삭제 - POST /dietRecord/delete */
public class DeleteDietRecordController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}

		if (!request.getMethod().equals("POST")) {
			return "redirect:/dietRecord/list";
		}
		String userId = UserSessionUtils.getLoginUserId(session);

		try {
			long recordId = Long.parseLong(request.getParameter("recordId"));
			DietRecordManager manager = DietRecordManager.getInstance();
			manager.deleteDietRecord(recordId, userId);
		} catch (RecordNotFoundException e) {
		} catch (NumberFormatException e) {
		}
		return "redirect:/dietRecord/list";
	}
}
