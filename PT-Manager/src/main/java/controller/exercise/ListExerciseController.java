package controller.exercise;

import java.util.List;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.ExerciseDTO;
import model.service.RoutineManager;

public class ListExerciseController implements Controller {
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            // return "redirect:/user/login/form";      
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        RoutineManager manager = RoutineManager.getInstance();

        String role = (String) session.getAttribute("role");  
        List<ExerciseDTO> exerciseList = manager.getAllExcerises();
        
        request.setAttribute("userRole", role);
        request.setAttribute("exerciseList", exerciseList);
        
        return "/exercise/exerciseList.jsp";        
    }
}