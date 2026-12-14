package controller.routine;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.RoutineManager;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.dto.RoutinePlanDTO;


public class ViewRoutineController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(DeleteRoutinePlanController.class);
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {          
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
              // return "redirect:/user/login/form";  
        return "redirect:/user/login";    
        }
        
        RoutineManager routineMan = RoutineManager.getInstance();
        
        String userId = (String) UserSessionUtils.getLoginUserId(session);
        String role = (String) session.getAttribute("role"); 
            
        try {
            int routineId = Integer.parseInt(request.getParameter("routineId"));
            RoutineDTO routine = routineMan.findRoutine(routineId);   // 루틴 정보 검색
            
            // userId, role 확인, personalTrainingId로 plans or items 불러오기
            List<RoutineItemDTO> items = routineMan.findRoutineItems(routineId);
            routine.setItems(items);
            
            List<Map<String, Object>> memberList = Collections.emptyList();
            List<RoutinePlanDTO> planList = Collections.emptyList();
            Map<Integer, RoutinePlanDTO> plans = new HashMap<>();
            if ("PTMEMBER".equals(role)) {
                Integer ptContractId = routineMan.findRoutineMemberContractId(routineId, userId);
                if (ptContractId != null) {
                    planList = routineMan.findRoutinePlans(routineId, ptContractId);
                    for (RoutinePlanDTO plan: planList) {
                        plans.put(plan.getRoutineItemId(), plan);
                    }
                }
                
            } else if (role.equals("TRAINER")) {
                memberList = routineMan.findRoutineMembers(routineId, userId);
                String selectedContract = request.getParameter("ptContractId");
                if (selectedContract != null) {
                    int selectedContractId = Integer.parseInt(selectedContract);
                    request.setAttribute("selectedContractId", selectedContractId);
                    planList = routineMan.findRoutinePlans(routineId, selectedContractId);
                    for (RoutinePlanDTO plan: planList) {
                        plans.put(plan.getRoutineItemId(), plan);
                    }
                }
            }
            
            request.setAttribute("curUserId", userId);
            request.setAttribute("routine", routine);       // 루틴 정보 저장
            request.setAttribute("memberList", memberList);
            request.setAttribute("plans", plans);
            
            return "/routine/routineView.jsp";              // 루틴 보기 화면으로 이동
        } catch (Exception e) {              
            return "redirect:/routine/list";
        }
    }
}