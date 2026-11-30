package controller.dietRecord;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.DietRecordManager;
import model.service.exception.RecordNotFoundException;
import model.dto.DietRecordDTO;

// 식단 기록 상세 보기
public class DetailDietRecordController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);

		try {
			long recordId = Long.parseLong(request.getParameter("recordId"));
			DietRecordManager manager = DietRecordManager.getInstance();
			DietRecordDTO dietRecord = manager.getDietRecord(recordId, userId);
			request.setAttribute("dietRecord", dietRecord);
		} catch (RecordNotFoundException e) {
			return "redirect:/dietRecord/list";
		} catch (NumberFormatException e) {
			return "redirect:/dietRecord/list";
		}

		return "/dietRecord/dietRecordDetailView.jsp";
	}
}
