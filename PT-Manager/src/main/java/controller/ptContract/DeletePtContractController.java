package controller.ptContract;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.PtContractDTO;
import model.service.PtContractManager;

/* 계약 삭제 */
public class DeletePtContractController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(DeletePtContractController.class);
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}

		if (request.getMethod().equals("GET")) {	// GET이면 삭제 안함
			return "redirect:/ptContract/list";
		}

        String detailUrl = "redirect:/ptContract/list";
		// POST
		try {
            PtContractManager contractMan = PtContractManager.getInstance();
	        String userId = UserSessionUtils.getLoginUserId(session);
			int ptContractId = Integer.parseInt(request.getParameter("ptContractId"));

			PtContractDTO contract = contractMan.findPtContractByKey(Map.of("ptContractId", ptContractId));
			// 권한 확인
	        if (userId == null || !userId.equals(contract.getTrainerId())) {
//	            session.setAttribute("routineDeleteError", "이 계약을 삭제할 권한이 없습니다.");
	        }
	        
			/* 루틴 plan + contract 삭제*/
	        contractMan.delete(ptContractId);
		} catch (Exception e) {
		    log.error("계약 삭제 실패. ptContractId={}",
                    request.getParameter("ptContractId"), e);
		}
        return detailUrl;
	}
}
