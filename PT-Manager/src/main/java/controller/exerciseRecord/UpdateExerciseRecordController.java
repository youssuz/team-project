package controller.exerciseRecord;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ExerciseRecordManager;
import model.service.exception.RecordNotFoundException;
import model.dto.ExerciseRecordDTO;

public class UpdateExerciseRecordController implements Controller {
	private static final String FORM = "/exerciseRecord/exerciseRecordEditForm.jsp";

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);

		ExerciseRecordManager manager = ExerciseRecordManager.getInstance();

		if (request.getMethod().equals("GET")) {
			try {
				long recordId = Long.parseLong(request.getParameter("recordId"));
				ExerciseRecordDTO exerciseRecord = manager.getExerciseRecord(recordId, userId);
				request.setAttribute("exerciseRecord", exerciseRecord);
			} catch (RecordNotFoundException e) {
				return "redirect:/exerciseRecord/list";
			} catch (NumberFormatException e) {
				return "redirect:/exerciseRecord/list";
			}
			return FORM;
		}

		request.setCharacterEncoding("UTF-8");	// 한글 깨짐 방지

		ExerciseRecordDTO exerciseRecord = null;
		try {
			long recordId = Long.parseLong(request.getParameter("recordId"));

			// 원래 기록 가져와서 값만 바꿈 (루틴은 그대로)
			exerciseRecord = manager.getExerciseRecord(recordId, userId);
			exerciseRecord.setExerciseDate(RecordParamUtils.toDate(request.getParameter("exerciseDate")));
			exerciseRecord.setDuration(RecordParamUtils.toInteger(request.getParameter("duration")));
			exerciseRecord.setAmount(RecordParamUtils.toText(request.getParameter("amount")));
			exerciseRecord.setMemo(RecordParamUtils.toText(request.getParameter("memo")));

			manager.updateExerciseRecord(exerciseRecord);
			return "redirect:/exerciseRecord/list";
		} catch (RecordNotFoundException e) {
			return "redirect:/exerciseRecord/list";
		} catch (Exception e) {
			request.setAttribute("updateFailed", true);
			request.setAttribute("exception", e);
			request.setAttribute("exerciseRecord", exerciseRecord);
			return FORM;
		}
	}
}
