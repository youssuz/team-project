package controller.bodyRecord;

import java.sql.Date;
import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.BodyRecordManager;
import model.service.PtContractManager;

/** GET /bodyRecord/list → bodyRecordList.jsp */
public class ListBodyRecordController implements Controller {
    private final BodyRecordManager manager = BodyRecordManager.getInstance();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String userId = SessionUtils.getLoginUserId(req);
        if (userId == null) {
            return "redirect:/user/login";
        }
        // 트레이너가 담당 회원 기록 볼 때 (ptContract 목록에서 memberId 넘어옴)
        String memberId = req.getParameter("memberId");
        if (memberId != null && !memberId.equals("")) {
            String role = (String) req.getSession().getAttribute("role");
            if (!"TRAINER".equals(role)
                    || PtContractManager.getInstance().countPtRelation(userId, memberId) == 0) {
                return "redirect:/ptContract/list";
            }
            userId = memberId;
            req.setAttribute("memberId", memberId);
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
        return "/bodyRecord/bodyRecordList.jsp";
    }
}