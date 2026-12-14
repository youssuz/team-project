package controller.bodyRecord;

import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.BodyRecordManager;
import model.service.exception.BodyRecordNotFoundException;
import model.service.PtContractManager;

/** GET /bodyRecord/view?bodyId= → bodyRecordDetailView.jsp */
public class ViewBodyRecordController implements Controller {
    private final BodyRecordManager manager = BodyRecordManager.getInstance();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String userId = SessionUtils.getLoginUserId(req);
        if (userId == null) {
            return "redirect:/user/login";
        }
        int bodyId = BodyRecordParams.toBodyId(req);
       // 트레이너가 담당 회원 기록 볼 때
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

        try {
            req.setAttribute("bodyRecord", manager.findBodyRecord(bodyId, userId));
            return "/bodyRecord/bodyRecordDetailView.jsp";
        } catch (BodyRecordNotFoundException e) {
            // 없는 기록이거나 남의 기록 → 목록으로
            return "redirect:/bodyRecord/list";
        }
    }
}