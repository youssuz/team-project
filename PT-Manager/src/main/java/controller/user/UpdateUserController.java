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

        // 1. GET 요청: 수정 폼 보여주기 (가장 먼저 처리)
        if (request.getMethod().equals("GET")) {
            AccountDTO currentAccount = manager.findAccount(userId);
            request.setAttribute("account", currentAccount);
            return "/user/editAccountForm.jsp";
        }

        // 2. POST 요청: 데이터 업데이트 로직
        try {
            // 먼저 기존 정보를 가져옵니다. (기존 값을 유지하기 위한 베이스)
            AccountDTO currentAccount = manager.findAccount(userId);
            AccountDTO updateAccount = new AccountDTO();
            updateAccount.setUserId(userId);

            // 파라미터 추출
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String password = request.getParameter("password");
            String heightStr = request.getParameter("height");

            // [핵심] 입력된 값만 업데이트하고, 빈 값이면 기존 값을 유지함
            updateAccount.setName((name != null && !name.trim().isEmpty()) ? name : currentAccount.getName());
            updateAccount.setEmail((email != null && !email.trim().isEmpty()) ? email : currentAccount.getEmail());
            updateAccount.setPhone((phone != null && !phone.trim().isEmpty()) ? phone : currentAccount.getPhone());
            updateAccount.setPassword((password != null && !password.trim().isEmpty()) ? password : currentAccount.getPassword());
            
            if (heightStr != null && !heightStr.trim().isEmpty()) {
                updateAccount.setHeight(Double.parseDouble(heightStr));
            } else {
                updateAccount.setHeight(currentAccount.getHeight());
            }

            log.debug("Update User Success: {}", updateAccount);
            manager.updateAccount(updateAccount);
            
            // 성공 메시지 저장 (Redirect를 위해 세션에 담는 것이 안전하지만, 
            // 일단 redirect 시 메시지 유지를 위해 세션 사용을 권장합니다)
            session.setAttribute("successMessage", "회원 정보가 수정되었습니다.");
            
            return "redirect:/user/editAccount";

        } catch (Exception e) {
            log.error("Update failed", e);
            request.setAttribute("errorMessage", "수정 중 오류 발생: " + e.getMessage());
            // 에러 발생 시에는 다시 폼으로 돌아감 (Forward)
            AccountDTO currentAccount = manager.findAccount(userId);
            request.setAttribute("account", currentAccount);
            return "/user/editAccountForm.jsp";
        }
    }
}
