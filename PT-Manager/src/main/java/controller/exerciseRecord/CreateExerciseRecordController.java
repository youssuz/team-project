package controller.exerciseRecord;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.service.ExerciseRecordManager;
import model.dto.ExerciseRecordDTO;
import model.dto.RoutineDTO;

/*
 * 운동 기록 등록
 * GET  /exerciseRecord/createForm : 등록 폼
 * POST /exerciseRecord/create : 등록
 */
public class CreateExerciseRecordController implements Controller {
	private static final String FORM = "/exerciseRecord/exerciseRecordCreateForm.jsp";

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		HttpSession session = request.getSession();
		if (!UserSessionUtils.hasLogined(session)) {
			return "redirect:/user/login";	// 로그인 안 했으면 로그인 화면으로
		}
		String userId = UserSessionUtils.getLoginUserId(session);
		ExerciseRecordManager manager = ExerciseRecordManager.getInstance();

		request.setAttribute("curUserId", userId);
		request.setAttribute("today", LocalDate.now().toString());

		// 루틴 드롭다운 목록
		List<RoutineDTO> routineList = manager.findSelectableRoutines(userId);
		request.setAttribute("routineList", routineList);

		if (request.getMethod().equals("GET")) {	// GET request
			return FORM;
		}

		// POST request
		request.setCharacterEncoding("UTF-8");

		ExerciseRecordDTO exerciseRecord = null;
		try {
			String routineType = RecordParamUtils.toText(request.getParameter("routineType"));
			Date exerciseDate = RecordParamUtils.toDate(request.getParameter("exerciseDate"));
			Integer duration = RecordParamUtils.toInteger(request.getParameter("duration"));
			String amount = RecordParamUtils.toText(request.getParameter("amount"));
			String memo = RecordParamUtils.toText(request.getParameter("memo"));

			exerciseRecord = new ExerciseRecordDTO();
			exerciseRecord.setRoutineType(routineType);
			exerciseRecord.setExerciseDate(exerciseDate);
			exerciseRecord.setDuration(duration);
			exerciseRecord.setAmount(amount);
			exerciseRecord.setMemo(memo);
			exerciseRecord.setUserId(userId);

			manager.createExerciseRecord(exerciseRecord);
			return "redirect:/exerciseRecord/list";
		} catch (Exception e) {
			request.setAttribute("createFailed", true);
			request.setAttribute("exception", e);
			request.setAttribute("exerciseRecord", exerciseRecord);
			return FORM;
		}
	}
}

