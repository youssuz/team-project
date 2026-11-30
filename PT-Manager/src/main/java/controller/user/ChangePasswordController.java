package controller.user;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.AccountDTO;
import model.service.UserManager;

public class ChangePasswordController implements Controller {

	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		UserManager manager = UserManager.getInstance();
		HttpSession session = request.getSession();
		String userId = UserSessionUtils.getLoginUserId(session);
		
		if (userId == null) {
			return "redirect:/user/login";
		}
		
		String currentPassword = request.getParameter("currentPassword");
		String newPassword = request.getParameter("newPassword");
		String newPassword2 = request.getParameter("newPassword2");
		
		if (newPassword == null || !newPassword.equals(newPassword2)) {
			request.setAttribute("passwordErrorMessage", "새 비밀번호가 일치하지 않습니다.");
			return "/user/editAccountForm.jsp";
		}
		
		AccountDTO account = manager.findAccount(userId);
		if (account == null || !account.getPassword().equals(currentPassword)) {
			request.setAttribute("passwordErrorMessage", "현재 비밀번호가 일치하지 않습니다.");
			return "/user/editAccountForm.jsp";
		}
		
		account.setPassword(newPassword);
		manager.updateAccount(account);
		
		request.setAttribute("passwordSuccessMessage", "비밀번호가 성공적으로 변경되었습니다.");
		return "/user/editAccountForm.jsp";
	}

}
