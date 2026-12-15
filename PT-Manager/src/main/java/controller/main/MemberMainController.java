package controller.main;

import java.util.List;
import java.util.Map;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.ExerciseRecordDTO;
import model.dto.RoutineDTO;
import model.service.MainManager;
import model.service.RoutineManager;

public class MemberMainController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
				
		String memberId = UserSessionUtils.getLoginUserId(session);
		MainManager mainManager = MainManager.getInstance();
		RoutineManager routineManager = RoutineManager.getInstance();

		int intakeCalorie = mainManager.getTodayIntakeCalorie(memberId);
		request.setAttribute("intakeCalorie", intakeCalorie);

		int totalDuration = mainManager.getTodayExerciseDuration(memberId);
		request.setAttribute("totalDuration", totalDuration);

		Map<String, Double> bodyChange = mainManager.getWeeklyBodyChange(memberId);
		request.setAttribute("bodyChange", bodyChange);

		List<RoutineDTO> myRoutineList = routineManager.findRoutineList(memberId, "MEMBER", null);
		request.setAttribute("myRoutineList", myRoutineList);
		
		List<ExerciseRecordDTO> recentExerciseList = mainManager.getRecentExerciseRecords(memberId);
		request.setAttribute("recentExerciseList", recentExerciseList);

		return "/main/memberMain.jsp";
		
	}

}
