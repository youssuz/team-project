package controller.routine;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.service.RoutineManager;

public class CreateRoutinePlanController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(CreateRoutinePlanController.class);
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        RoutineManager manager = RoutineManager.getInstance();
        
        String userId = UserSessionUtils.getLoginUserId(session);
        request.setAttribute("curUserId", userId);

        if (request.getMethod().equals("GET")) {    // GET request
            String rawId = request.getParameter("routineId");
            int routineId = Integer.parseInt(rawId);
            
            RoutineDTO routine = manager.findRoutine(routineId);   // 루틴 정보 검색
            if (routine == null) {
                return "redirect:/routine/view";
            }
            
            List<RoutineItemDTO> items = manager.findRoutineItems(routine.getRoutineId());
            routine.setItems(items);
            
            request.setAttribute("routine", routine);       // 루틴 정보 저장
            request.setAttribute("routineItems", items);
        }

        // POST request
        try {
//           String routineName = request.getParameter("routineName");
//           String createDateStr = request.getParameter("createDate");
//           String note = request.getParameter("note");
//           String[] exerciseListStr = request.getParameterValues("exerciseId");
//           
//           List<Integer> exerciseList = new ArrayList<>();
//
//           if (exerciseListStr != null) {
//               for (String value : exerciseListStr) {
//                   if (!value.isBlank()) {
//                       exerciseList.add(Integer.parseInt(value));
//                   }
//               }
//           }
//           RoutineDTO routine = new RoutineDTO(routineName, createDate, note, userId);
//           routineMan.create(routine, exerciseList);
//           
//           log.debug("Create routine: {}", routine);
            return "redirect:/routine/view";
        } catch (Exception e) {
                request.setAttribute("exception", e);
            return "/routine/routinePlanForm.jsp";
        }
    }
}
