package controller.exerciseRecord;

import java.util.List;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ExerciseRecordManager;
import model.service.PtContractManager;
import model.service.exception.RecordNotFoundException;
import model.dto.ExerciseRecordDTO;
import model.dto.RecordRoutineItemDTO;

// 운동 기록 상세
public class DetailExerciseRecordController implements Controller {
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		request.setAttribute("curUserId", userId);

		// 트레이너가 담당 회원 기록 볼 때 (ptContract 목록에서 memberId 넘어옴)
		String memberId = request.getParameter("memberId");
		if (memberId != null && !memberId.equals("")) {
			String role = (String) session.getAttribute("role");
			PtContractManager ptManager = PtContractManager.getInstance();
			if (!"TRAINER".equals(role) || ptManager.countPtRelation(userId, memberId) == 0) {
				return "redirect:/ptContract/list";	// 담당 회원 아니면 못 봄
			}
			userId = memberId;
			request.setAttribute("memberId", memberId);
		}

		ExerciseRecordManager manager = ExerciseRecordManager.getInstance();

		ExerciseRecordDTO exerciseRecord;
		try {
			long recordId = Long.parseLong(request.getParameter("recordId"));
			exerciseRecord = manager.getExerciseRecord(recordId, userId);
			request.setAttribute("exerciseRecord", exerciseRecord);
		} catch (RecordNotFoundException e) {
			return "redirect:/exerciseRecord/list";
		} catch (NumberFormatException e) {
			return "redirect:/exerciseRecord/list";
		}

		// 루틴 운동 목록 + 세트
		try {
			List<RecordRoutineItemDTO> routineDetail = manager.findRoutineDetail(exerciseRecord);
			request.setAttribute("routineDetail", routineDetail);

			boolean hasTarget = false;	// 목표 있는지
			for (RecordRoutineItemDTO item : routineDetail) {
				if (item.isHasTarget()) {
					hasTarget = true;
				}
			}
			request.setAttribute("routineHasTarget", hasTarget);
		} catch (Exception e) {
			request.setAttribute("routineDetailFailed", true);
		}

		return "/exerciseRecord/exerciseRecordDetailView.jsp";
	}
}
