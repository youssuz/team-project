package controller.bodyRecord;

import java.sql.Date;
import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.BodyRecordManager;

/** GET /bodyRecord/list → bodyRecordList.jsp */
public class ListBodyRecordController implements Controller {
    private final BodyRecordManager manager = BodyRecordManager.getInstance();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String userId = SessionUtils.getLoginUserId(req);
        if (userId == null) {
            return "redirect:/user/login";
        }

        Date startDate = null, endDate = null;
        try {
            startDate = BodyRecordParams.toDate(req.getParameter("startDate"));
            endDate = BodyRecordParams.toDate(req.getParameter("endDate"));
        } catch (IllegalArgumentException e) {
            // 날짜 형식이 이상하면 그냥 전체 조회되게.. 아닌가 오류 떠야하나
        }

        req.setAttribute("bodyRecordList", manager.findBodyRecordList(userId, startDate, endDate));
        req.setAttribute("weeklyStats", manager.findWeeklyStats(userId, startDate, endDate));
        req.setAttribute("startDate", startDate);
        req.setAttribute("endDate", endDate);
        return "/WEB-INF/bodyRecord/bodyRecordList.jsp";
    }
}