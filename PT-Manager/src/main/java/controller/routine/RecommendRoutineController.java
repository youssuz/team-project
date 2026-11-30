package controller.routine;

import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.RecommendManager;

/*
 * GET  /routine/recommend → routineRecommendRequest.jsp
 * POST /routine/recommend (periodDays, exerciseCount) → recommendedRoutineResultView.jsp
*/

public class RecommendRoutineController implements Controller {
    private final RecommendManager manager = RecommendManager.getInstance();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String userId = SessionUtils.getLoginUserId(req);
        if (userId == null) {
            return "redirect:/user/login";
        }
        
    	if (!SessionUtils.isPost(req)) {
            return "/WEB-INF/routine/routineRecommendRequest.jsp";
        }

        int periodDays = toInt(req.getParameter("periodDays"), 14);
        int exerciseCount = toInt(req.getParameter("exerciseCount"), 5);

        // 범위 밖 값은 RecommendManager가 기본값으로 보정
        req.setAttribute("recommendResult", manager.recommendRoutine(userId, periodDays, exerciseCount));
        req.setAttribute("exerciseCount", exerciseCount);
        return "/WEB-INF/routine/recommendedRoutineResultView.jsp";
    }

    private int toInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}