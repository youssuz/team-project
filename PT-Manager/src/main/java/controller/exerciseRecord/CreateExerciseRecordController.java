package controller.exerciseRecord;

import java.time.LocalDate;

import controller.Controller;
import controller.utils.RecordParamUtils;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.ExerciseRecordDTO;
import model.service.ExerciseRecordManager;

/*
 * 운동 기록 등록
 * GET  /exerciseRecord/createForm : 등록 폼 보여줌
 * POST /exerciseRecord/create : 등록하고 목록으로 이동, 실패하면 다시 폼으로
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
		request.setAttribute("curUserId", userId);
		request.setAttribute("today", LocalDate.now().toString());
		// 루틴 드롭다운 목록 (등록 실패해서 폼으로 돌아갈 때도 필요해서 위에서 미리 넣어둠)
		request.setAttribute("routineList", ExerciseRecordManager.getInstance().findSelectableRoutines(userId));

		if (request.getMethod().equals("GET")) {
			return FORM;
		}

		request.setCharacterEncoding("UTF-8");	// 한글 깨짐 방지
		ExerciseRecordDTO exerciseRecord = null;
		try {
			exerciseRecord = fromRequest(request, userId);
			ExerciseRecordManager.getInstance().createExerciseRecord(exerciseRecord);
			return "redirect:/exerciseRecord/list";
		} catch (Exception e) {
			request.setAttribute("createFailed", true);
			request.setAttribute("e", e);
			request.setAttribute("exerciseRecord", exerciseRecord);
			return FORM;
		}
	}

	// 폼에서 받은 값으로 DTO 만들기 (수정할 때도 이거 같이 씀)
	static ExerciseRecordDTO fromRequest(HttpServletRequest request, String userId) {
		ExerciseRecordDTO rec = new ExerciseRecordDTO();
		rec.setRoutineType(toRoutineType(request.getParameter("routineType")));
		rec.setExerciseDate(RecordParamUtils.toDate(request.getParameter("exerciseDate"), "운동 날짜", true));
		rec.setDuration(RecordParamUtils.toInteger(request.getParameter("duration"), "운동 시간", 1, 1440));
		rec.setAmount(RecordParamUtils.checkBytes(
				RecordParamUtils.trimToNull(request.getParameter("amount")), 100, "운동량"));
		rec.setMemo(RecordParamUtils.checkBytes(
				RecordParamUtils.trimToNull(request.getParameter("memo")), 500, "메모"));
		rec.setUserId(userId);
		return rec;
	}

	// 드롭다운에서 고른 routineId 검사 (빈 값이면 선택 안 한 것)
	// routineType 컬럼이 VARCHAR2(5)라서 숫자 5자리까지만 들어감
	private static String toRoutineType(String value) {
		String v = RecordParamUtils.trimToNull(value);
		if (v == null) return null;
		if (!v.matches("\\d{1,5}")) {
			throw new IllegalArgumentException("루틴 선택이 올바르지 않습니다.");
		}
		return v;
	}
}