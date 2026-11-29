package controller.dietRecord;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;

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
 * GET : 수정 폼, POST : 수정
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

		if (request.getMethod().equals("GET")) {	// GET request
			try {
				long recordId = Long.parseLong(request.getParameter("recordId"));
				DietRecordDTO dietRecord = manager.getDietRecord(recordId, userId);
				request.setAttribute("dietRecord", dietRecord);
			} catch (RecordNotFoundException e) {
				return "redirect:/dietRecord/list";
			} catch (NumberFormatException e) {
				return "redirect:/dietRecord/list";
			}
			return FORM;
		}

		// POST request
		request.setCharacterEncoding("UTF-8");

		DietRecordDTO dietRecord = null;
		try {
			long recordId = Long.parseLong(request.getParameter("recordId"));
			Date mealDate = RecordParamUtils.toDate(request.getParameter("mealDate"));
			String eatTimeStr = request.getParameter("eatTime");
			String foodName = RecordParamUtils.toText(request.getParameter("foodName"));
			Double amount = RecordParamUtils.toDouble(request.getParameter("amount"));
			String memo = RecordParamUtils.toText(request.getParameter("memo"));

			Timestamp eatTime = null;
			if (mealDate != null && !RecordParamUtils.isEmpty(eatTimeStr)) {
				LocalTime time = LocalTime.parse(eatTimeStr.trim());
				eatTime = Timestamp.valueOf(LocalDateTime.of(mealDate.toLocalDate(), time));
			}

			dietRecord = new DietRecordDTO();
			dietRecord.setDietRecordId(recordId);
			dietRecord.setMealDate(mealDate);
			dietRecord.setEatTime(eatTime);
			dietRecord.setFoodName(foodName);
			dietRecord.setAmount(amount);
			dietRecord.setMemo(memo);
			dietRecord.setUserId(userId);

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
