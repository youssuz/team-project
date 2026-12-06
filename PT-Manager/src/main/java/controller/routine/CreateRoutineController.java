package controller.routine;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.domain.Exercise;
import model.dto.RoutineDTO;
import model.service.RoutineManager;

public class CreateRoutineController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(CreateRoutineController.class);
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            // return "redirect:/user/login/form";      
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        RoutineManager routineMan = RoutineManager.getInstance();
        String userId = UserSessionUtils.getLoginUserId(session);
        request.setAttribute("curUserId", userId);

        LocalDate createDate = LocalDate.now();
        if (request.getMethod().equals("GET")) {    // GET request
            List<Exercise> exerciseList = routineMan.getAllExcerises();

            request.setAttribute("createDate", createDate);
            request.setAttribute("exerciseList", exerciseList);
            return "/routine/routineForm.jsp";
        }

//        AccountDTO member = null;
//        if ("searchMember".equals(request.getParameter("actionType"))) {
//            String searchId = request.getParameter("memberIdQuery");
//            if (searchId != null && !searchId.trim().isEmpty()) {
//                member = userMan.findAccount(searchId.trim());
//            }
//            if (member == null) {
//                request.setAttribute("searchedFail", true);
//            } else {
//                request.setAttribute("foundMember", member);
//            }
//            return "/ptContract/ptContractForm.jsp";
//        }
        
        // POST request
        try {
           String routineName = request.getParameter("routineName");
           String createDateStr = request.getParameter("createDate");
           String note = request.getParameter("note");
           String[] exerciseListStr = request.getParameterValues("exerciseId");
           
           createDate = LocalDate.parse(createDateStr);
           
           List<Integer> exerciseList = new ArrayList<>();

           if (exerciseListStr != null) {
               for (String value : exerciseListStr) {
                   if (!value.isBlank()) {
                       exerciseList.add(Integer.parseInt(value));
                   }
               }
           }
           RoutineDTO routine = new RoutineDTO(routineName, createDate, note, userId);
           routineMan.create(routine, exerciseList);
           
           log.debug("Create routine: {}", routine);
           return "redirect:/routine/list";
        } catch (Exception e) {
                request.setAttribute("exception", e);
                List<Exercise> exerciseList = routineMan.getAllExcerises();

                request.setAttribute("createDate", createDate);
                request.setAttribute("exerciseList", exerciseList);
            return "/routine/routineForm.jsp";
        }
    }
}
