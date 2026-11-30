package controller.dietRecord;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.DietRecordManager;
import model.service.exception.RecordNotFoundException;

/* 식단 기록 상세 보기 - GET /dietRecord/detail?recordId= */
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
			long recordId = RecordParamUtils.toId(request.getParameter("recordId"));
			request.setAttribute("dietRecord",
					DietRecordManager.getInstance().getDietRecord(recordId, userId));
		} catch (RecordNotFoundException | IllegalArgumentException e) {
			return "redirect:/dietRecord/list";	// 없는 기록이거나 남의 기록이면 목록으로
		}
		return "/dietRecord/dietRecordDetailView.jsp";
	}
}