package controller.user;

import org.slf4j.*;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.AccountDTO;
import model.service.UserManager;

public class LoginController implements Controller {
	private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
	
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		if (request.getMethod().equals("GET")) { // GET request
			return "/user/login.jsp";
		}
		
		// POST request
		String userId = request.getParameter("userId");
		String password = request.getParameter("password");
		
		try {
			UserManager manager = UserManager.getInstance();
			
			// 로그인 실패
			if (!manager.login(userId, password)) {
				request.setAttribute("loginFailed", true);
				request.setAttribute("errorMessage", "로그인을 실패했습니다.");
				request.setAttribute("userId", userId);
				return "/user/login.jsp";
			}
			
			// 로그인 성공
			AccountDTO account = manager.findAccount(userId);
			if (account == null) {
				throw new Exception("사용자 정보를 찾을 수 없습니다.");
			}

			/*
			 * UserManager.login(userId, password) 메서드가 로그인에 성공하면 
			 * 해당 사용자의 정보가 담긴 AccountDTO를 반환하도록 설계
			 * 세션에 사용자 아이디와 역할도 함께 저장하면 이후 다른 페이지를 이동할 때(권한 체크, 상단 메뉴 구성)도 좋음
			 */
			
			// 세션에 사용자 아이디와 역할 저장
			HttpSession session = request.getSession();
			session.setAttribute(UserSessionUtils.USER_SESSION_KEY, userId); // ID 저장
			session.setAttribute("loginUserName", account.getName()); // 이름 저장
			session.setAttribute("role", account.getRole()); // 권한 저장
			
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
		} catch (Exception e) {
			logger.error("로그인 처리 중 에러 발생: ", e);
			
			request.setAttribute("loginFailed", true);
			request.setAttribute("errorMessage", "로그인을 실패했습니다.");
			request.setAttribute("userId", userId);
			return "/user/login.jsp";
		}
	}
}
