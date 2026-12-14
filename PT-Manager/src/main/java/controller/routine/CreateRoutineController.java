package controller.routine;

import java.time.LocalDate;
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
import model.dto.ExerciseCandidateDTO;
import model.dto.PtContractDTO;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.service.PtContractManager;
import model.service.RoutineManager;

public class CreateRoutineController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(CreateRoutineController.class);
    private String loadForm(HttpServletRequest request, String userId) throws Exception {
        RoutineManager routineMan = RoutineManager.getInstance();
        List<ExerciseCandidateDTO> exerciseList = routineMan.getAllExcerises();

        LocalDate now = LocalDate.now();
        request.setAttribute("createdDate", now);
        request.setAttribute("exerciseList", exerciseList);
        return "/routine/routineForm.jsp";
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

        if (request.getMethod().equals("GET")) {    // GET request
            return loadForm(request, userId);
        }
        
        // POST request
        try {
           String routineName = request.getParameter("routineName");
           LocalDate createdDate = LocalDate.parse(request.getParameter("createdDate"));
           String note = request.getParameter("note");
           String[] exerciseListStr = request.getParameterValues("exerciseId");
           
           List<Integer> exerciseList = new ArrayList<>();

           if (exerciseListStr != null) {
               for (String value : exerciseListStr) {
                   if (!value.isBlank()) {
                       exerciseList.add(Integer.parseInt(value));
                   }
               }
           }
           RoutineDTO routine = new RoutineDTO(routineName, createdDate, note, userId);
           routineMan.createRoutine(routine, exerciseList);
           
           log.debug("Create routine: {}", routine);
           return "redirect:/routine/list";
        } catch (Exception e) {
            request.setAttribute("exception", e);
            return loadForm(request, userId);
        }
    }
}
