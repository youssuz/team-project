package controller.main;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.TrainerMainManager;

public class TrainerMainController implements Controller {
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		
		String memberId = UserSessionUtils.getLoginUserId(session);
		
		TrainerMainManager manager = TrainerMainManager.getInstance();
		
		
		request.setAttribute("ptMemberCount", manager.getPtMemberCount(memberId));
		request.setAttribute("activeContractList", manager.findActiveContractList(memberId, null));
		
		return "/main/trainerMain.jsp";
	}

}
