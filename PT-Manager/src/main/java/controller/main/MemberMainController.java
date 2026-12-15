package controller.main;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.ExerciseRecordDTO;
import model.dto.WeeklyBodyStatDTO;
import model.service.BodyRecordManager;
import model.service.ExerciseRecordManager;
import model.service.RoutineManager;

public class MemberMainController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		
		String memberId = UserSessionUtils.getLoginUserId(session);
		ExerciseRecordManager exerciseMan = ExerciseRecordManager.getInstance();
		
		//오늘 운동 시간 함계
		Date today = Date.valueOf(LocalDate.now());
		int todayMinutes = 0;
		for (ExerciseRecordDTO record: exerciseMan.findExerciseRecords(memberId, today, today)) {
			if(record.getDuration() != null) {
				todayMinutes += record.getDuration();
			}
		}
		request.setAttribute("todayMinutes", todayMinutes);
		
		request.setAttribute("exerciseRecordList", exerciseMan.findExerciseRecords(memberId, null, null));;
		request.setAttribute("routineList", RoutineManager.getInstance().findRoutineList(memberId, "MEMBER", null));
		
		List<WeeklyBodyStatDTO> stats = BodyRecordManager.getInstance().findWeeklyStats(memberId, null, null);
		if (stats.size() >= 2) {
			WeeklyBodyStatDTO last = stats.get(stats.size() - 1);
			WeeklyBodyStatDTO prev = stats.get(stats.size() - 2);
			request.setAttribute("weightDiff", diff(last.getAvgWeight(), prev.getAvgWeight()));
			request.setAttribute("muscleDiff", diff(last.getAvgMuscleMass(), prev.getAvgMuscleMass()));
			request.setAttribute("fatDiff", diff(last.getAvgBodyFatRate(), prev.getAvgBodyFatRate()));
		}
		
		return "/main/memberMain.jsp";
	}

	//둘 중 하나 없으면 - 표시
	private Double diff(Double current, Double previous) {
		if (current == null || previous == null) {
			return null;
		}
		return current - previous;
	}
}
