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
import model.service.PtContractManager;
import model.dto.DietRecordDTO;

/* 식단 기록 목록 - GET /dietRecord/list?startDate=&endDate=&memberId= */
public class ListDietRecordController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);

		// 트레이너가 담당 회원 기록 볼 때 (ptContract 목록에서 memberId 넘어옴)
		String memberId = request.getParameter("memberId");
		if (memberId != null && !memberId.equals("")) {
			String role = (String) session.getAttribute("role");
			PtContractManager ptManager = PtContractManager.getInstance();
			if (!"TRAINER".equals(role) || ptManager.countPtRelation(userId, memberId) == 0) {
				return "redirect:/ptContract/list";	// 담당 회원 아니면 못 봄
			}
			userId = memberId;
			request.setAttribute("memberId", memberId);
		}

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
