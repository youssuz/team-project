package controller.main;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.PtContractDTO;
import model.dto.TrainerDTO;
import model.service.MainManager;
import model.service.PtContractManager;
import model.service.TrainerManager;
import model.service.exception.PtContractNotFoundException;

public class PtMemberMainController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		
		String memberId = UserSessionUtils.getLoginUserId(session);
		TrainerManager trainerManager = TrainerManager.getInstance();
		MainManager mainManager = MainManager.getInstance();
		PtContractManager contractManager = PtContractManager.getInstance();
		
		try {
			TrainerDTO trainer = trainerManager.findTrainerByMemberId(memberId);
			request.setAttribute("trainer", trainer);
			
			List<PtContractDTO> activeContractList = mainManager.findActiveContractList(trainer.getTrainerId(), memberId);
			
			if (activeContractList != null && !activeContractList.isEmpty()) {
				PtContractDTO activeContract = activeContractList.get(0);
		        request.setAttribute("activeContract", activeContract);
		        
		        if (activeContract.getDayOfTheWeek() != null && activeContract.getTrainingAt() != null) {
		        	LocalDateTime nextClassDate = contractManager.findNextClassDate(activeContract.getDayOfTheWeek(), activeContract.getTrainingAt());

		        	if (nextClassDate != null) {
		                LocalDate today = LocalDate.now();
		                LocalDate classDay = nextClassDate.toLocalDate();

		                String dayPrefix;
		                if (classDay.equals(today)) {
		                    dayPrefix = "오늘";
		                } else if (classDay.equals(today.plusDays(1))) {
		                    dayPrefix = "내일";
		                } else {
		                    dayPrefix = nextClassDate.format(DateTimeFormatter.ofPattern("E", Locale.KOREAN));
		                }

		                String dateAndTime = nextClassDate.format(DateTimeFormatter.ofPattern("(MM/dd) HH:mm"));
		                request.setAttribute("nextClassFormatted", dayPrefix + dateAndTime);
		            }
		        }
		        
		        
		    }
			
			
		} catch (PtContractNotFoundException e) {
		    request.setAttribute("activeContract", null);
		}

		return "/main/ptMemberMain.jsp";
	}

}
