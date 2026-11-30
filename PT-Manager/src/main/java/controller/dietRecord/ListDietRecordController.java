package controller.dietRecord;

import java.sql.Date;
import java.util.List;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.DietRecordDTO;
import model.service.DietRecordManager;

/* 식단 기록 목록 - GET /dietRecord/list?startDate=&endDate= (날짜는 안 넣어도 됨) */
public class ListDietRecordController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);	// 사이드바에 아이디 표시

		DietRecordManager manager = DietRecordManager.getInstance();
		List<DietRecordDTO> dietRecordList;
		try {
			Date startDate = RecordParamUtils.toDate(request.getParameter("startDate"), "시작일", false);
			Date endDate = RecordParamUtils.toDate(request.getParameter("endDate"), "종료일", false);
			dietRecordList = manager.findDietRecords(userId, startDate, endDate);
		} catch (IllegalArgumentException e) {
			// 날짜를 잘못 넣으면 경고 띄우고 전체 목록 보여줌
			request.setAttribute("searchFailed", true);
			request.setAttribute("e", e);
			dietRecordList = manager.findDietRecords(userId, null, null);
		}

		request.setAttribute("dietRecordList", dietRecordList);
		return "/dietRecord/dietRecordList.jsp";
	}
}