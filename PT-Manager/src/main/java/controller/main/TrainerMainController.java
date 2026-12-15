package controller.main;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.PtContractDTO;
import model.dto.RoutineDTO;
import model.service.PtContractManager;
import model.service.RoutineManager;
import model.service.MainManager;
import model.service.exception.PtContractNotFoundException;

public class TrainerMainController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		
		String memberId = UserSessionUtils.getLoginUserId(session);
		
		MainManager manager = MainManager.getInstance();
		PtContractManager contractManager = PtContractManager.getInstance();
		RoutineManager routineManager = RoutineManager.getInstance();
	
		request.setAttribute("ptMemberCount", manager.getPtMemberCount(memberId));
		
		try {
			// active 계약 조회
			List<PtContractDTO> activeContractList = manager.findActiveContractList(memberId, null);
			request.setAttribute("activeContractList", activeContractList);
			
			LocalDate today = LocalDate.now();
			DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
			
			List<Map<String, String>> todayScheduleList = new ArrayList<>();
			
			for (PtContractDTO contract : activeContractList) {
				if (contract.getDayOfTheWeek() != null && contract.getTrainingAt() != null) {
					LocalDateTime nextClassDate = contractManager.findNextClassDate(contract.getDayOfTheWeek(), contract.getTrainingAt());
					
					if (nextClassDate != null && nextClassDate.toLocalDate().equals(today)) {
						Map<String, String> schedule = new HashMap<>();
						schedule.put("time", nextClassDate.format(timeFormatter));
						schedule.put("memberName", contract.getmName());
						todayScheduleList.add(schedule);
					}
				}
			}
			
			todayScheduleList.sort(Comparator.comparing(s->s.get("time")));
			
			request.setAttribute("todayScheduleList", todayScheduleList);
			request.setAttribute("todayClassCount", todayScheduleList.size());
			
			List<RoutineDTO> routineList = routineManager.findRoutineList(memberId, "TRAINER", null);
			request.setAttribute("routineList", routineList);
			
			request.setAttribute("withoutAnyRoutineCount", manager.getCountWithoutAnyRoutine(memberId));
			
			int expiringSoonCount = manager.countExpiringSoonMembers(activeContractList);
			request.setAttribute("expiringSoonCount", expiringSoonCount);
			
		} catch (PtContractNotFoundException e) {
			request.setAttribute("activeContractList", Collections.emptyList());
			request.setAttribute("todayScheduleList", Collections.emptyList());
			request.setAttribute("todayClassCount", 0);
		}
		
		return "/main/trainerMain.jsp";
	}

}
