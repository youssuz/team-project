package controller.routine;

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
import model.service.RoutineManager;

/* 루틴 배정 삭제 */
public class DeleteRoutinePlanController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(DeleteRoutinePlanController.class);
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}

		if (!"POST".equals(request.getMethod())) {	// GET이면 삭제 안함
			return "redirect:/routine/list";
		}
		String detailUrl = "redirect:/routine/list";
		// POST
		try {
            RoutineManager routineMan = RoutineManager.getInstance();
            PtContractManager contractMan = PtContractManager.getInstance();
            
            String userId = UserSessionUtils.getLoginUserId(session);
            int routineId = Integer.parseInt(request.getParameter("routineId"));
            int ptContractId = Integer.parseInt(request.getParameter("ptContractId"));
            PtContractDTO contract = contractMan.findPtContractByKey(Map.of("ptContractId", ptContractId));

            // 권한 확인
            if (contract == null || !userId.equals(contract.getTrainerId())) {
                session.setAttribute("routineDeleteError", "이 루틴 배정을 취소할 권한이 없습니다.");
                
                detailUrl = "redirect:/routine/view?routineId=" + routineId;
                return detailUrl;
            }
            
            /* 루틴 plan 삭제*/
            routineMan.deleteRoutinePlans(Map.of("routineId", routineId, "ptContractId", ptContractId));
            detailUrl = "redirect:/routine/view?routineId=" + routineId;
		} catch (Exception e) {
		    log.error("배정 취소 실패. routineId={}, ptContractId={}",
		            request.getParameter("routineId"),
		            request.getParameter("ptContractId"), e);
		}
        return detailUrl;
	}
}
