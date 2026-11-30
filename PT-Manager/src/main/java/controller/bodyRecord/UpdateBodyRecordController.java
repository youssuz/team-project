package controller.bodyRecord;

import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.dto.BodyRecordDTO;
import model.service.BodyRecordManager;
import model.service.exception.BodyRecordNotFoundException;
import model.service.exception.ExistingBodyRecordException;

/*
 * GET  /bodyRecord/update?bodyId= → 기존 값을 채운 bodyEditForm.jsp
 * POST /bodyRecord/update →
 * 성공: redirect /bodyRecord/list
 * 실패: updateFailed, exception, bodyRecord 와 함께 폼으로 복귀
*/

public class UpdateBodyRecordController implements Controller {
    private static final String FORM = "/WEB-INF/bodyRecord/bodyEditForm.jsp";
    private final BodyRecordManager manager = BodyRecordManager.getInstance();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String userId = SessionUtils.getLoginUserId(req);
        if (userId == null) {
            return "redirect:/user/login";
        }
        int bodyId = BodyRecordParams.toBodyId(req);

        if (!SessionUtils.isPost(req)) {
            try {
                req.setAttribute("bodyRecord", manager.findBodyRecord(bodyId, userId));
                return FORM;
            } catch (BodyRecordNotFoundException e) {
                return "redirect:/bodyRecord/list";
            }
        }

        BodyRecordDTO record = null;
        try {
            record = BodyRecordParams.toDTO(req, userId);
            record.setBodyId(bodyId);
            manager.update(record);
            return "redirect:/bodyRecord/list";
        } catch (ExistingBodyRecordException | BodyRecordNotFoundException | IllegalArgumentException e) {
            if (record == null) { // 형식 오류로 DTO를 못 만든 경우에도 bodyId는 유지
                record = new BodyRecordDTO();
                record.setBodyId(bodyId);
            }
            req.setAttribute("updateFailed", true);
            req.setAttribute("exception", e);
            req.setAttribute("bodyRecord", record);
            return FORM;
        }
    }
}