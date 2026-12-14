package controller.routine;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.RoutineManager;

/*
 * POST /routine/recommend/save (routineName, note, exerciseId 여러 개)
 * → DB 접근 없이 추천 결과를 루틴 생성 폼으로 forward (실제 저장은 루틴 생성 폼에서 CreateRoutineController가 처리)
 *
 * 루틴 생성 폼에 넘기는 request 속성
 *  - routineName : String
 *  - note        : String
 *  - exerciseIds : List<Integer>  (화면 순서 = sequence)
*/

public class ApplyRecommendedRoutineController implements Controller {
    /** TODO: 수지님이 만든 루틴 생성 폼 경로로 맞춰야함 (일단은 MVC설계서 기준으로 작성함 → /routine/createForm.jsp) */
    private static final String ROUTINE_CREATE_FORM = "/routine/routineForm.jsp";

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
    	if (SessionUtils.getLoginUserId(req) == null) {
            return "redirect:/user/login";
        }
    	
    	if (!SessionUtils.isPost(req)) {
            return "redirect:/routine/recommend";
        }

        List<Integer> exerciseIds = new ArrayList<>();
        String[] ids = req.getParameterValues("exerciseId");
        if (ids != null) {
            for (String id : ids) {
                try {
                    exerciseIds.add(Integer.valueOf(id));
                } catch (NumberFormatException ignore) {
                }
            }
        }

        req.setAttribute("routineName", req.getParameter("routineName"));
        req.setAttribute("note", req.getParameter("note"));
        req.setAttribute("exerciseIds", exerciseIds);
        
        req.setAttribute("exerciseList", RoutineManager.getInstance().getAllExcerises());
        req.setAttribute("createdDate", LocalDate.now());
        return ROUTINE_CREATE_FORM;
    }
}