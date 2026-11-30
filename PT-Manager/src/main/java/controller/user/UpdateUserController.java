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

public class UpdateUserController implements Controller {
	private static final Logger log = LoggerFactory.getLogger(UpdateUserController.class);

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
    		UserManager manager = UserManager.getInstance();
    		
		HttpSession session = request.getSession();
    		String userId = UserSessionUtils.getLoginUserId(session);
    		if (userId == null) {
    			return "redirect:/user/login";
    		}
    	
	    	if (request.getMethod().equals("GET")) {	    		
	    		// GET request: 회원정보 수정 form 요청
	    		request.setAttribute("account", manager.findAccount(userId));
	    		return "/user/editAccountForm.jsp";
		}	
	    	
	    	// POST request 처리 (입력된 회원정보를 parameter에서 추출)
	    	AccountDTO updateAccount = manager.findAccount(userId);
	    	try {
	    		updateAccount.setPassword(request.getParameter("password"));
	    		updateAccount.setName(request.getParameter("name"));
	    		updateAccount.setEmail(request.getParameter("email"));
	    		updateAccount.setPhone(request.getParameter("phone"));
	    		updateAccount.setHeight(Double.parseDouble(request.getParameter("height")));
	    		
	    		log.debug("Update User : {}", updateAccount);

	    		manager.updateAccount(updateAccount);		// 사용자 정보 변경 처리	
	    		request.setAttribute("successMessage", "회원 정보가 수정되었습니다.");
	    	} catch (Exception e) {
	    		log.error("Update failed", e);
	    		request.setAttribute("errorMessage", e.getMessage());
	    	}
	    	
	    	request.setAttribute("account", updateAccount);
	    return "redirect:/user/register";
    }
}
