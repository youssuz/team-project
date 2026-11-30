package controller.bodyRecord;

import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.BodyRecordManager;
import model.service.exception.BodyRecordNotFoundException;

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
        

        try {
            req.setAttribute("bodyRecord", manager.findBodyRecord(bodyId, userId));
            return "/WEB-INF/bodyRecord/bodyRecordDetailView.jsp";
        } catch (BodyRecordNotFoundException e) {
            // 없는 기록이거나 남의 기록 → 목록으로
            return "redirect:/bodyRecord/list";
        }
    }
}