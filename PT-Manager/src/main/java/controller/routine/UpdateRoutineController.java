package controller.routine;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.Controller;
import controller.utils.UserSessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.dto.ExerciseCandidateDTO;
import model.dto.RoutineDTO;
import model.dto.RoutineItemDTO;
import model.service.RoutineManager;

public class UpdateRoutineController implements Controller {
    private static final Logger log = LoggerFactory.getLogger(UpdateRoutineController.class);
    private String loadUpdateForm(HttpServletRequest request, String userId, List<RoutineItemDTO> items) throws Exception {
        RoutineManager routineMan = RoutineManager.getInstance();
        
        int routineId = Integer.parseInt(request.getParameter("routineId"));
        RoutineDTO routine = routineMan.findRoutine(routineId);
        if (routine == null || !userId.equals(routine.getCreatorId())) {
            return "redirect:/routine/list";
        }
        
        routine.setItems(items);
        
        List<ExerciseCandidateDTO> exerciseList = routineMan.getAllExcerises();

        request.setAttribute("routine", routine);
        request.setAttribute("exerciseList", exerciseList);
        return "/routine/routineUpdateForm.jsp";
    }
    private List<RoutineItemDTO> readItems(HttpServletRequest request, int routineId, List<RoutineItemDTO> items, List<Integer> deleteItemIds) {
        String[] itemIds = request.getParameterValues("routineItemId"); // 새로 추가 시 null
        String[] exerciseIds = request.getParameterValues("exerciseId");
        
        if (itemIds == null && exerciseIds == null) {
            throw new IllegalArgumentException("운동을 하나 이상 선택하세요.");
        }
        
        if (itemIds == null || exerciseIds == null || itemIds.length != exerciseIds.length) {
            throw new IllegalArgumentException("운동 목록이 올바르지 않습니다.");
        }
        
        Map<Integer, Integer> original = new HashMap<>();
        for (RoutineItemDTO item : items) { // 기존 운동 item
            original.put(
                    item.getRoutineItemId(),
                    item.getExerciseId()
            );
        }
        List<RoutineItemDTO> updateItemList = new ArrayList<>();

        for (int i = 0; i < itemIds.length; i++) {
            // 운동을 선택하지 않은 빈 행
            if (itemIds[i].isBlank() && exerciseIds[i].isBlank()) {
                continue;
            }

            int exerciseId = Integer.parseInt(exerciseIds[i]);

            RoutineItemDTO item = new RoutineItemDTO();

            // 기존 운동인 경우
            if (!itemIds[i].isBlank()) {
                int routineItemId = Integer.parseInt(itemIds[i]);
                Integer oldExerciseId = original.remove(routineItemId);

                // 다른 루틴의 운동, 중복 ID, 기존 운동 변경 방지
                if (oldExerciseId == null || oldExerciseId != exerciseId) {
                    throw new IllegalArgumentException( "기존 운동 정보가 올바르지 않습니다.");
                }
                item.setRoutineItemId(routineItemId);
            }

            // 기존 운동과 신규 운동 공통 설정
            item.setExerciseId(exerciseId);
            updateItemList.add(item);
        }
        
        if (updateItemList.isEmpty()) {
            throw new IllegalArgumentException("운동을 하나 이상 선택하세요.");
        }
        // 기존 운동 중 화면에서 삭제된 routineItemId
        deleteItemIds.addAll(original.keySet());
        return updateItemList;
    }
    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 로그인 여부 확인
        HttpSession session = request.getSession();
        if (!UserSessionUtils.hasLogined(session)) {
            return "redirect:/user/login";      // login form 요청으로 redirect
        }
        RoutineManager routineMan = RoutineManager.getInstance();
        String userId = UserSessionUtils.getLoginUserId(session);
        request.setAttribute("curUserId", userId);
        int routineId = Integer.parseInt(request.getParameter("routineId"));
        List<RoutineItemDTO> items = routineMan.findRoutineItems(routineId);
        
        if (request.getMethod().equals("GET")) {    // GET request
            return loadUpdateForm(request, userId, items);
        }
        
        // POST request
        try {
           String routineName = request.getParameter("routineName");
           String note = request.getParameter("note");
           
           List<Integer> deleteItemIds = new ArrayList<>();
           List<RoutineItemDTO> updateItemList = readItems(request, routineId, items, deleteItemIds);
           RoutineDTO updateRoutine = new RoutineDTO(routineId, routineName, note, userId);
           
           routineMan.updateRoutine(updateRoutine, updateItemList, deleteItemIds);
           
           log.debug("Update routine: {}", updateRoutine);
           return "redirect:/routine/view?routineId=" + routineId;
        } catch (Exception e) {
            log.error("Failed to update routine " + routineId, e);
            
            request.setAttribute("exception", e);
            return loadUpdateForm(request, userId, items);
        }
    }
}
