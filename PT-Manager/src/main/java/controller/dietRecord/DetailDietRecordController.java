package controller.dietRecord;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.DietRecordManager;
import model.service.PtContractManager;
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
