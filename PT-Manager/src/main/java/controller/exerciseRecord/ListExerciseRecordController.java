package controller.exerciseRecord;

import java.sql.Date;
import java.util.List;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ExerciseRecordManager;
import model.service.PtContractManager;
import model.dto.ExerciseRecordDTO;

/* 운동 기록 목록 - GET /exerciseRecord/list?startDate=&endDate=&memberId= */
public class ListExerciseRecordController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);	// 사이드바에 아이디 표시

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

		ExerciseRecordManager manager = ExerciseRecordManager.getInstance();
		List<ExerciseRecordDTO> exerciseRecordList;

		String startDateStr = request.getParameter("startDate");
		String endDateStr = request.getParameter("endDate");

		try {
			Date startDate = RecordParamUtils.toDate(startDateStr);
			Date endDate = RecordParamUtils.toDate(endDateStr);
			exerciseRecordList = manager.findExerciseRecords(userId, startDate, endDate);
		} catch (IllegalArgumentException e) {
			// 날짜 잘못 넣으면 전체 목록
			request.setAttribute("searchFailed", true);
			request.setAttribute("exception", e);
			exerciseRecordList = manager.findExerciseRecords(userId, null, null);
		}

		request.setAttribute("exerciseRecordList", exerciseRecordList);
		return "/exerciseRecord/exerciseRecordList.jsp";
	}
}
