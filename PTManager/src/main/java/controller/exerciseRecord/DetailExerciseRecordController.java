package controller.exerciseRecord;

import controller.Controller;
import controller.RecordParamUtils;
import controller.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;

import service.ExerciseRecordManager;
import service.RecordNotFoundException;
import service.dto.ExerciseRecordDTO;
import service.dto.RoutinePlanDTO;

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

		// 오른쪽에 띄울 루틴 세부 내용, 여기서 에러 나도 기록 상세는 보이게 따로 잡음
		try {
			List<RoutinePlanDTO> routineDetail = manager.findRoutineDetail(exerciseRecord);
			request.setAttribute("routineDetail", routineDetail);
			boolean hasTarget = false;	// 목표 세트가 하나라도 있으면 목표 칸까지 보여줌
			for (RoutinePlanDTO plan : routineDetail) {
				if (plan.getTargetSets() > 0 || plan.getTargetWeight() != null) hasTarget = true;
			}
			request.setAttribute("routineHasTarget", hasTarget);
		} catch (Exception e) {
			request.setAttribute("routineDetailFailed", true);
		}
		return "/exerciseRecord/exerciseRecordDetailView.jsp";
	}
}
