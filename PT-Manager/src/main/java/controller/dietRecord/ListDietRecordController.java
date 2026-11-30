package controller.dietRecord;

import java.sql.Date;
import java.util.List;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.DietRecordManager;
import model.dto.DietRecordDTO;

/* 식단 기록 목록 - GET /dietRecord/list?startDate=&endDate= */
public class ListDietRecordController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);

		DietRecordManager manager = DietRecordManager.getInstance();
		List<DietRecordDTO> dietRecordList;

		String startDateStr = request.getParameter("startDate");
		String endDateStr = request.getParameter("endDate");

		try {
			Date startDate = RecordParamUtils.toDate(startDateStr);
			Date endDate = RecordParamUtils.toDate(endDateStr);
			dietRecordList = manager.findDietRecords(userId, startDate, endDate);
		} catch (IllegalArgumentException e) {
			request.setAttribute("searchFailed", true);
			request.setAttribute("exception", e);
			dietRecordList = manager.findDietRecords(userId, null, null);
		}

		request.setAttribute("dietRecordList", dietRecordList);
		return "/dietRecord/dietRecordList.jsp";
	}
}
