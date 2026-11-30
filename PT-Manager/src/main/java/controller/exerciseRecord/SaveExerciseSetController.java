package controller.exerciseRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ExerciseRecordManager;
import model.service.exception.RecordNotFoundException;

// 세트 추가
public class SaveExerciseSetController implements Controller {
	private static final Logger log = LoggerFactory.getLogger(SaveExerciseSetController.class);

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		if (!request.getMethod().equals("POST")) {
			return "redirect:/exerciseRecord/list";
		}
		String userId = UserSessionUtils.getLoginUserId(session);

		long recordId;
		try {
			recordId = Long.parseLong(request.getParameter("recordId"));
		} catch (NumberFormatException e) {
			return "redirect:/exerciseRecord/list";
		}

		try {
			int routineItemId = Integer.parseInt(request.getParameter("routineItemId"));
			double weight = Double.parseDouble(request.getParameter("weight"));
			int reps = Integer.parseInt(request.getParameter("reps"));

			ExerciseRecordManager manager = ExerciseRecordManager.getInstance();
			manager.addPerformedSet(recordId, userId, routineItemId, weight, reps);
		} catch (RecordNotFoundException e) {
			return "redirect:/exerciseRecord/list";
		} catch (Exception e) {
			log.debug("세트 저장 실패: {}", e.getMessage());
			return "redirect:/exerciseRecord/detail?recordId=" + recordId + "&setFailed=true";
		}
		return "redirect:/exerciseRecord/detail?recordId=" + recordId;
	}
}
