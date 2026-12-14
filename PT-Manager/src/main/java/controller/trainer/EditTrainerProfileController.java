package controller.trainer;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.TrainerDTO;
import model.service.TrainerManager;

public class EditTrainerProfileController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		
		String trainerId = UserSessionUtils.getLoginUserId(session);
		TrainerManager trainerMan = TrainerManager.getInstance();
		
		if (request.getMethod().equals("GET")) {
			TrainerDTO trainer = trainerMan.findTrainer(trainerId);
			request.setAttribute("trainer", trainer);
			return "/trainer/editTrainerProfile.jsp";
		}
		
		// POST
		try {
			int careerYear = Integer.parseInt(request.getParameter("careerYear"));
			String introduction = request.getParameter("introduction");
			
			TrainerDTO updateTrainer = new TrainerDTO();
			updateTrainer.setTrainerId(trainerId);
			updateTrainer.setCareerYear(careerYear);
			updateTrainer.setIntroduction(introduction);
			
			trainerMan.updateTrainerProfile(updateTrainer);
			
			request.setAttribute("trainer", trainerMan.findTrainer(trainerId));
			request.setAttribute("successMessage", "프로필이 성공적으로 수정되었습니다.");
			return "/trainer/editTrainerProfile.jsp";
		} catch (Exception e) {
			request.setAttribute("errorMessage", "수정 중 오류가 발생했습니다.");
			request.setAttribute("trainer", trainerMan.findTrainer(trainerId));
			return "/trainer/editTrainerProfile.jsp";
		}
	}
	
}
