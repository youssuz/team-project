package controller.dietRecord;

import java.sql.Date;
import java.time.LocalDate;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.dto.DietRecordDTO;
import model.service.DietRecordManager;

/*
 * 식단 기록 등록
 * GET  /dietRecord/createForm : 등록 폼 보여줌
 * POST /dietRecord/create : 등록하고 목록으로 이동, 실패하면 다시 폼으로
*/

public class CreateDietRecordController implements Controller {
	private static final String FORM = "/dietRecord/dietRecordCreateForm.jsp";

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);
		request.setAttribute("today", LocalDate.now().toString());

		if (request.getMethod().equals("GET")) {
			return FORM;
		}

		request.setCharacterEncoding("UTF-8");	// 한글 깨짐 방지
		DietRecordDTO dietRecord = null;
		try {
			dietRecord = fromRequest(request, userId);
			DietRecordManager.getInstance().createDietRecord(dietRecord);
			return "redirect:/dietRecord/list";
		} catch (Exception e) {
			request.setAttribute("createFailed", true);
			request.setAttribute("e", e);
			request.setAttribute("dietRecord", dietRecord);
			return FORM;
		}
	}

	// 폼에서 받은 값으로 DTO 만들기 (수정할 때도 이거 같이 씀)
	static DietRecordDTO fromRequest(HttpServletRequest request, String userId) {
		DietRecordDTO rec = new DietRecordDTO();
		Date mealDate = RecordParamUtils.toDate(request.getParameter("mealDate"), "식사 날짜", true);
		rec.setMealDate(mealDate);
		rec.setEatTime(RecordParamUtils.toTimestamp(mealDate, request.getParameter("eatTime"), "식사 시간"));
		rec.setFoodName(RecordParamUtils.checkBytes(
				RecordParamUtils.required(request.getParameter("foodName"), "음식 이름"), 100, "음식 이름"));
		rec.setAmount(RecordParamUtils.toDouble(request.getParameter("amount"), "섭취량", 0, 99999));
		rec.setMemo(RecordParamUtils.checkBytes(
				RecordParamUtils.trimToNull(request.getParameter("memo")), 500, "메모"));
		rec.setUserId(userId);
		return rec;
	}
}