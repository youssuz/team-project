package controller.dietRecord;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import controller.Controller;
import controller.RecordParamUtils;
import controller.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.DietRecordManager;
import service.dto.DietRecordDTO;

// 식단 기록 등록
public class CreateDietRecordController implements Controller {
	private static final String FORM = "/dietRecord/dietRecordCreateForm.jsp";

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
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
			Date mealDate = RecordParamUtils.toDate(request.getParameter("mealDate"));
			String eatTimeStr = request.getParameter("eatTime");
			String foodName = RecordParamUtils.toText(request.getParameter("foodName"));
			Double amount = RecordParamUtils.toDouble(request.getParameter("amount"));
			String memo = RecordParamUtils.toText(request.getParameter("memo"));

			// 날짜 + 시간
			Timestamp eatTime = null;
			if (mealDate != null && !RecordParamUtils.isEmpty(eatTimeStr)) {
				LocalTime time = LocalTime.parse(eatTimeStr.trim());
				eatTime = Timestamp.valueOf(LocalDateTime.of(mealDate.toLocalDate(), time));
			}

			dietRecord = new DietRecordDTO();
			dietRecord.setMealDate(mealDate);
			dietRecord.setEatTime(eatTime);
			dietRecord.setFoodName(foodName);
			dietRecord.setAmount(amount);
			dietRecord.setMemo(memo);
			dietRecord.setUserId(userId);

			DietRecordManager manager = DietRecordManager.getInstance();
			manager.createDietRecord(dietRecord);
			return "redirect:/dietRecord/list";
		} catch (Exception e) {
			request.setAttribute("createFailed", true);
			request.setAttribute("e", e);
			request.setAttribute("dietRecord", dietRecord);
			return FORM;
		}
	}
}
