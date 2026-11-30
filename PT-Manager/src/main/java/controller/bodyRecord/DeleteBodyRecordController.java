package controller.bodyRecord;

import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.service.BodyRecordManager;
import model.service.exception.BodyRecordNotFoundException;

/*
 * POST /bodyRecord/delete (bodyId) → 
 * 성공: redirect /bodyRecord/list
 * 실패: deleteFailed, exception 과 함께 상세 화면으로
*/

public class DeleteBodyRecordController implements Controller {
    private final BodyRecordManager manager = BodyRecordManager.getInstance();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String userId = SessionUtils.getLoginUserId(req);
        if (userId == null) {
            return "redirect:/user/login";
        }
        
    	if (!SessionUtils.isPost(req)) { // 주소창으로 GET 요청하면 삭제하지 않음
            return "redirect:/bodyRecord/list";
        }

        int bodyId = BodyRecordParams.toBodyId(req);

        try {
            manager.remove(bodyId, userId);
            return "redirect:/bodyRecord/list";
        } catch (BodyRecordNotFoundException e) {
            try {
                req.setAttribute("bodyRecord", manager.findBodyRecord(bodyId, userId));
            } catch (BodyRecordNotFoundException notFound) {
                return "redirect:/bodyRecord/list"; // 이미 없는 기록이면 목록으로
            }
            req.setAttribute("deleteFailed", true);
            req.setAttribute("exception", e);
            return "/WEB-INF/bodyRecord/bodyRecordDetailView.jsp";
        }
    }
}