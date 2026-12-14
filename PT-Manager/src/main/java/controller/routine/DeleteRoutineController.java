package controller.routine;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.RoutineDTO;
import model.service.RoutineManager;

/* 운동 기록 삭제 */
public class DeleteRoutineController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}

		if (request.getMethod().equals("GET")) {	// GET이면 삭제 안함
			return "redirect:/routine/list";
		}

        String detailUrl = "redirect:/routine/list";
		// POST
		try {
            RoutineManager manager = RoutineManager.getInstance();
	        String userId = UserSessionUtils.getLoginUserId(session);
			int routineId = Integer.parseInt(request.getParameter("routineId"));
			
			RoutineDTO routine = manager.findRoutine(routineId);
			// 권한 확인
	        if (userId == null || !userId.equals(routine.getCreatorId())) {
	            session.setAttribute("routineDeleteError", "이 루틴을 삭제할 권한이 없습니다.");
	            detailUrl = "redirect:/routine/view?routineId=" + routineId;
	            return detailUrl;
	        }
	        
			/* 루틴 + item + plan 삭제*/
			manager.deleteRoutine(routineId, userId);
		} catch (Exception e) {
		}
        return detailUrl;
	}
}
