package controller.trainer;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.TrainerDTO;
import model.service.TrainerManager;

public class ViewMyTrainerController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		
		String memberId = UserSessionUtils.getLoginUserId(session);
		TrainerManager trainerMan = TrainerManager.getInstance();
		
		// 담당 트레이너 정보 조회
		TrainerDTO trainer = trainerMan.findTrainerByMemberId(memberId);
		request.setAttribute("trainer", trainer);
		
		return "/trainer/myTrainerView.jsp";
	}

}
