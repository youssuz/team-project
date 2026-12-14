package controller.routine;

import java.util.List;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.RoutineDTO;
import model.service.RoutineManager;

public class ListRoutineController implements Controller {
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            // return "redirect:/user/login/form";      
            return "redirect:/user/login";      // login form 요청으로 redirect
        }

        String userId = (String) UserSessionUtils.getLoginUserId(session);
        String role = (String) session.getAttribute("role");  

        RoutineManager manager = RoutineManager.getInstance();
        
        boolean canCreateRoutine = true;
        if (role.equals("PTMEMBER"))
                canCreateRoutine = false;
        
        String keyword = request.getParameter("keyword");
        List<RoutineDTO> routineList = manager.findRoutineList(userId, role, keyword); 

        // userList 객체와 현재 로그인한 사용자 ID를 request에 저장하여 전달
        request.setAttribute("curUserId", userId);
        request.setAttribute("routineList", routineList);
        request.setAttribute("userRole", role);
        request.setAttribute("canCreateRoutine", canCreateRoutine);
        request.setAttribute("keyword", keyword);

        // 사용자 리스트 화면으로 이동(forwarding)
        return "/routine/routineList.jsp";        
    }

}