package controller.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.AccountDTO;
import model.service.UserManager;

public class DeleteUserController implements Controller {
	private static final Logger log = LoggerFactory.getLogger(DeleteUserController.class);

	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		// 로그인 여부 확인
		if (!UserSessionUtils.hasLogined(request.getSession())) {
			return "redirect:/user/login";
		}
		
		UserManager manager = UserManager.getInstance();
		HttpSession session = request.getSession();
		
		String deleteId = (String) request.getParameter("userId");
		log.debug("Current Login User ID: {}", deleteId);
		
		if (!deleteId.equals("admin") && // 삭제하려는 사용자가 관리자가 아니어야 함 (관리자 계정은 삭제 불가)
			(UserSessionUtils.isLoginUser("admin", session) || // 현재 사용자가 관리자이거나 (다른 계정 삭제 가능)
			UserSessionUtils.isLoginUser(deleteId, session))) { // 현재 사용자가 자신의 계정을 삭제하는 경우 (가능)
			manager.deleteAccount(deleteId); // 사용자 정보 삭제
			
			if (UserSessionUtils.isLoginUser("admin", session)) {
				// 코드 추가
			}
			else {
				return "redirect:/user/logout";
			}
		}
		
		// 삭제가 불가능한 경우
		AccountDTO account = manager.findAccount(deleteId);
		request.setAttribute("account", account);
		request.setAttribute("deleteFailed", true);
		
		String message = (UserSessionUtils.isLoginUser("admin", session)) ? "시스템 관리자 정보는 삭제할 수 없습니다." : "타인의 정보는 삭제할 수 없습니다.";
		request.setAttribute("exception", new IllegalStateException(message));
		
		String role = account.getRole();
		
		if (role.equals("TRAINER")) {
			return "redirect:/main/trainerMain";
		} else if (role.equals("PTMEMBER")) {
			return "redirect:/main/ptMemberMain";
		} else if (role.equals("MEMBER")){
			return "redirect:/main/memberMain";
		} else {
			throw new Exception("알 수 없는 사용자 역할입니다.");
		}
	}
	
	
}
