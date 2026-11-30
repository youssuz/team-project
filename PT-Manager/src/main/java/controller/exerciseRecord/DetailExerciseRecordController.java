package controller.exerciseRecord;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.ExerciseRecordDTO;
import model.dto.RecordRoutineItemDTO;
import model.service.ExerciseRecordManager;
import model.service.exception.RecordNotFoundException;

import java.util.List;

/* 운동 기록 상세 보기 - GET /exerciseRecord/detail?recordId= */
public class DetailExerciseRecordController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);

		ExerciseRecordManager manager = ExerciseRecordManager.getInstance();
		ExerciseRecordDTO exerciseRecord;
		try {
			long recordId = RecordParamUtils.toId(request.getParameter("recordId"));
			exerciseRecord = manager.getExerciseRecord(recordId, userId);
			request.setAttribute("exerciseRecord", exerciseRecord);
		} catch (RecordNotFoundException | IllegalArgumentException e) {
			return "redirect:/exerciseRecord/list";	// 없는 기록이거나 남의 기록이면 목록으로
		}

		// 세트 저장하다 실패해서 돌아온 경우 메시지 한 번만 보여주고 지움
		Object setSaveError = session.getAttribute("setSaveError");
		if (setSaveError != null) {
			request.setAttribute("setSaveError", setSaveError);
			session.removeAttribute("setSaveError");
		}
		if (session.getAttribute("setSaved") != null) {
			request.setAttribute("setSaved", true);
			session.removeAttribute("setSaved");
		}

		// 오른쪽에 띄울 루틴 세부 내용 + 세트, 여기서 에러 나도 기록 상세는 보이게 따로 잡음
		try {
			List<RecordRoutineItemDTO> routineDetail = manager.findRoutineDetail(exerciseRecord);
			request.setAttribute("routineDetail", routineDetail);
			boolean hasTarget = false;	// 목표가 하나라도 있으면 목표 줄까지 보여줌
			for (RecordRoutineItemDTO item : routineDetail) {
				if (item.isHasTarget()) hasTarget = true;
			}
			request.setAttribute("routineHasTarget", hasTarget);
		} catch (Exception e) {
			request.setAttribute("routineDetailFailed", true);
		}
		return "/exerciseRecord/exerciseRecordDetailView.jsp";
	}
}