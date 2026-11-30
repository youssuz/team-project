package controller.exerciseRecord;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.ExerciseRecordDTO;
import model.service.ExerciseRecordManager;
import model.service.exception.RecordNotFoundException;

/*
 * 운동 기록 수정
 * GET  /exerciseRecord/update?recordId= : 수정 폼 보여줌
 * POST /exerciseRecord/update : 수정하고 목록으로 이동, 실패하면 다시 폼으로
 */
public class UpdateExerciseRecordController implements Controller {
	private static final String FORM = "/exerciseRecord/exerciseRecordEditForm.jsp";

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);
		ExerciseRecordManager manager = ExerciseRecordManager.getInstance();
		// 루틴 드롭다운 목록 (수정 실패해서 폼으로 돌아갈 때도 필요해서 위에서 미리 넣어둠)
		request.setAttribute("routineList", manager.findSelectableRoutines(userId));

		if (request.getMethod().equals("GET")) {
			try {
				long recordId = RecordParamUtils.toId(request.getParameter("recordId"));
				request.setAttribute("exerciseRecord", manager.getExerciseRecord(recordId, userId));
			} catch (RecordNotFoundException | IllegalArgumentException e) {
				return "redirect:/exerciseRecord/list";
			}
			return FORM;
		}

		request.setCharacterEncoding("UTF-8");	// 한글 깨짐 방지
		ExerciseRecordDTO exerciseRecord = null;
		try {
			long recordId = RecordParamUtils.toId(request.getParameter("recordId"));
			exerciseRecord = CreateExerciseRecordController.fromRequest(request, userId);
			exerciseRecord.setExerciseRecordId(recordId);
			manager.updateExerciseRecord(exerciseRecord);
			return "redirect:/exerciseRecord/list";
		} catch (RecordNotFoundException e) {
			return "redirect:/exerciseRecord/list";
		} catch (Exception e) {
			request.setAttribute("updateFailed", true);
			request.setAttribute("e", e);
			request.setAttribute("exerciseRecord", exerciseRecord);
			return FORM;
		}
	}
}