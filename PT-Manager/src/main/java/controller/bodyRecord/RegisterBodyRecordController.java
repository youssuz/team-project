package controller.bodyRecord;

import controller.Controller;
import controller.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.dto.BodyRecordDTO;
import model.service.BodyRecordManager;
import model.service.exception.ExistingBodyRecordException;

/**
 * GET  /bodyRecord/register → bodyRecordCreateForm.jsp
 * POST /bodyRecord/register → 
 * 성공: redirect /bodyRecord/list
 * 실패: registerFailed, exception, bodyRecord 와 함께 폼으로 복귀
 */
public class RegisterBodyRecordController implements Controller {
    private static final String FORM = "/WEB-INF/bodyRecord/bodyRecordCreateForm.jsp";
    private final BodyRecordManager manager = BodyRecordManager.getInstance();

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String userId = SessionUtils.getLoginUserId(req);
        if (userId == null) {
            return "redirect:/user/login";
        }
        
    	if (!SessionUtils.isPost(req)) {
            return FORM;
        }

        BodyRecordDTO record = null;
        try {
            record = BodyRecordParams.toDTO(req, userId);
            manager.create(record);
            return "redirect:/bodyRecord/list";
        } catch (ExistingBodyRecordException | IllegalArgumentException e) {
            req.setAttribute("registerFailed", true);
            req.setAttribute("exception", e);
            req.setAttribute("bodyRecord", record);
            return FORM;
        }
    }
}