package controller.routine;

import java.util.ArrayList;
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
import model.dto.PtContractDTO;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.dto.RoutinePlanDTO;
import model.service.PtContractManager;
import model.service.RoutineManager;

public class CreateRoutinePlanController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(CreateRoutinePlanController.class);
    private String loadPlanForm(HttpServletRequest request, int routineId, String userId) throws Exception {
        RoutineManager routineMan = RoutineManager.getInstance();
        PtContractManager contractMan = PtContractManager.getInstance();
        
        RoutineDTO routine = routineMan.findRoutine(routineId);   // 루틴 정보 검색
        if (routine == null) {
            return "redirect:/routine/list";
        }
        List<RoutineItemDTO> items = routineMan.findRoutineItems(routine.getRoutineId());
        routine.setItems(items);
        request.setAttribute("routine", routine);
        
        Map<Integer, String> memberList = new HashMap<>();
        try {
            List<PtContractDTO> contractList = contractMan.findContractList(userId, null);

            for (PtContractDTO contract: contractList) {
                memberList.put(contract.getPtContractId(), contract.getmName());
            }
        } catch (Exception e) {
            if (request.getAttribute("exception") == null)
                request.setAttribute("exception", e);
        }
        request.setAttribute("memberList", memberList);
        return "/routine/routinePlanForm.jsp";
    }
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        RoutineManager routineMan = RoutineManager.getInstance();
        
        String userId = UserSessionUtils.getLoginUserId(session);
        request.setAttribute("curUserId", userId);
        int routineId = Integer.parseInt(request.getParameter("routineId"));

        if (request.getMethod().equals("GET")) {    // GET request
            
            return loadPlanForm(request, routineId, userId);
        }

        // POST request
        try {
            String[] routineItemIds = request.getParameterValues("routineItemId");
            String[] weights = request.getParameterValues("targetWeight");
            String[] reps = request.getParameterValues("targetReps");
            String[] sets = request.getParameterValues("targetSets");
            
            if (routineItemIds == null || weights == null || reps == null || sets == null
                    || routineItemIds.length == 0
                    || routineItemIds.length != weights.length
                    || routineItemIds.length != reps.length
                    || routineItemIds.length != sets.length) {
                throw new IllegalArgumentException("운동별 목표 입력이 누락되었습니다.");
            }
            
            int ptContractId = Integer.parseInt(request.getParameter("ptContractId"));
            List<RoutinePlanDTO> planList = new ArrayList<>(routineItemIds.length);
            for (int i = 0; i < routineItemIds.length; i++) {
                RoutinePlanDTO plan = new RoutinePlanDTO();
                plan.setRoutineItemId(Integer.parseInt(routineItemIds[i]));
                plan.setTargetWeight(weights[i].isBlank() ? 0.0 : Double.parseDouble(weights[i]));
                plan.setTargetReps(reps[i].isBlank() ? 0 :Integer.parseInt(reps[i]));
                plan.setTargetSets(sets[i].isBlank() ? 0 :Integer.parseInt(sets[i]));
                planList.add(plan);
                
                log.debug("Create plan: {}", plan);
            }
           int result = routineMan.createPlan(ptContractId, planList);
           if (result != planList.size()) {
               throw new IllegalStateException("운동별 목표를 저장하지 못했습니다.");
           }
           
           return "redirect:/routine/view?routineId=" + routineId;
        } catch (Exception e) {
                request.setAttribute("exception", e);
            return loadPlanForm(request, routineId, userId);
        }
    }
}
