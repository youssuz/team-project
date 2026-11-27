package controller.dietRecord;

import controller.Controller;
import controller.RecordParamUtils;
import controller.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.DietRecordManager;
import service.RecordNotFoundException;
import service.dto.DietRecordDTO;

/*
 * 식단 기록 수정
 * GET  /dietRecord/update?recordId= : 수정 폼 보여줌
 * POST /dietRecord/update : 수정하고 목록으로 이동, 실패하면 다시 폼으로
 */
public class UpdateDietRecordController implements Controller {
	private static final String FORM = "/dietRecord/dietRecordEditForm.jsp";

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);
		DietRecordManager manager = DietRecordManager.getInstance();

		if (request.getMethod().equals("GET")) {
			try {
				long recordId = RecordParamUtils.toId(request.getParameter("recordId"));
				request.setAttribute("dietRecord", manager.getDietRecord(recordId, userId));
			} catch (RecordNotFoundException | IllegalArgumentException e) {
				return "redirect:/dietRecord/list";
			}
			return FORM;
		}

		request.setCharacterEncoding("UTF-8");	// 한글 깨짐 방지
		DietRecordDTO dietRecord = null;
		try {
			long recordId = RecordParamUtils.toId(request.getParameter("recordId"));
			dietRecord = CreateDietRecordController.fromRequest(request, userId);
			dietRecord.setDietRecordId(recordId);
			manager.updateDietRecord(dietRecord);
			return "redirect:/dietRecord/list";
		} catch (RecordNotFoundException e) {
			return "redirect:/dietRecord/list";
		} catch (Exception e) {
			request.setAttribute("updateFailed", true);
			request.setAttribute("e", e);
			request.setAttribute("dietRecord", dietRecord);
			return FORM;
		}
	}
}
