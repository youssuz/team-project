package controller.routine;

import java.util.List;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.RoutineManager;
import model.service.exception.RoutineNotFoundException;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;


public class ViewRoutineController implements Controller {
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {          
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
              // return "redirect:/user/login/form";  
        return "redirect:/user/login";    
        }
        
        RoutineManager manager = RoutineManager.getInstance();
        
        String userId = UserSessionUtils.getLoginUserId(session);
        request.setAttribute("curUserId", userId);
        String rawId = request.getParameter("routineId");
        int routineId = Integer.parseInt(rawId);
            
        RoutineDTO routine = null;
        try {
            routine = manager.findRoutine(routineId);   // 루틴 정보 검색
        } catch (RoutineNotFoundException e) {              
            return "redirect:/user/list";
        }   
        // userId, role 확인, personalTrainingId로 plans or items 불러오기
        List<RoutineItemDTO> items = manager.findRoutineItems(routine.getRoutineId());
        routine.setItems(items);
        
        List<String> memberList = manager.findRoutineMembers(routineId, userId);

        request.setAttribute("routine", routine);       // 루틴 정보 저장
        request.setAttribute("routineItems", items);
        request.setAttribute("memberList", memberList);
        return "/routine/routineView.jsp";              // 루틴 보기 화면으로 이동
    }
}