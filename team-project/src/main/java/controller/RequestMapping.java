package controller;

import java.util.HashMap;
import java.util.Map;

import controller.bodyRecord.DeleteBodyRecordController;
import controller.bodyRecord.ListBodyRecordController;
import controller.bodyRecord.RegisterBodyRecordController;
import controller.bodyRecord.UpdateBodyRecordController;
import controller.bodyRecord.ViewBodyRecordController;
import controller.routine.ApplyRecommendedRoutineController;
import controller.routine.RecommendRoutineController;

public class RequestMapping {
    private final Map<String, Controller> mappings = new HashMap<>();

    public void initMapping() {
        // 신체 기록 관리
        mappings.put("/bodyRecord/list", new ListBodyRecordController());         // GET
        mappings.put("/bodyRecord/view", new ViewBodyRecordController());         // GET
        mappings.put("/bodyRecord/register", new RegisterBodyRecordController()); // GET: 폼, POST: 등록
        mappings.put("/bodyRecord/update", new UpdateBodyRecordController());     // GET: 폼, POST: 수정
        mappings.put("/bodyRecord/delete", new DeleteBodyRecordController());     // POST

        // 운동 루틴 추천
        mappings.put("/routine/recommend", new RecommendRoutineController());             // GET: 폼, POST: 추천
        mappings.put("/routine/recommend/save", new ApplyRecommendedRoutineController()); // POST
    }

    public Controller findController(String uri) {
        return mappings.get(uri);
    }
}
