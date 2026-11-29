package controller;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.dietRecord.CreateDietRecordController;
import controller.dietRecord.DeleteDietRecordController;
import controller.dietRecord.DetailDietRecordController;
import controller.dietRecord.ListDietRecordController;
import controller.dietRecord.UpdateDietRecordController;
import controller.exerciseRecord.CreateExerciseRecordController;
import controller.exerciseRecord.DeleteExerciseRecordController;
import controller.exerciseRecord.DeleteExerciseSetController;
import controller.exerciseRecord.DetailExerciseRecordController;
import controller.exerciseRecord.ListExerciseRecordController;
import controller.exerciseRecord.SaveExerciseSetController;
import controller.exerciseRecord.UpdateExerciseRecordController;
import controller.routine.ListRoutineController;
import controller.routine.ViewRoutineController;

public class RequestMapping {
    private static final Logger logger = LoggerFactory.getLogger(DispatcherServlet.class);
    
    // 각 요청 uri에 대한 controller 객체를 저장할 HashMap 생성
    private Map<String, Controller> mappings = new HashMap<String, Controller>();

    public void initMapping() {
    	// 각 uri에 대응되는 controller 객체를 생성 및 저장        
        // mappings.put("/user/login/form", new ForwardController("/user/loginForm.jsp"));  // 아래의 요청으로 통합
        mappings.put("/", new ForwardController("index.jsp"));
        mappings.put("/routine/list", new ListRoutineController()); 
        mappings.put("/routine/view", new ViewRoutineController()); 

        // 운동 기록
        mappings.put("/exerciseRecord/list", new ListExerciseRecordController());
        CreateExerciseRecordController createExerciseRecord = new CreateExerciseRecordController();
        mappings.put("/exerciseRecord/createForm", createExerciseRecord);	// GET: 등록 form
        mappings.put("/exerciseRecord/create", createExerciseRecord);		// POST: 등록
        mappings.put("/exerciseRecord/detail", new DetailExerciseRecordController());
        mappings.put("/exerciseRecord/update", new UpdateExerciseRecordController());	// GET: form, POST: 수정
        mappings.put("/exerciseRecord/delete", new DeleteExerciseRecordController());
        mappings.put("/exerciseRecord/sets", new SaveExerciseSetController());	// POST: 세트 하나 추가
        mappings.put("/exerciseRecord/sets/delete", new DeleteExerciseSetController());	// POST: 세트 하나 삭제

        // 식단 기록
        mappings.put("/dietRecord/list", new ListDietRecordController());
        CreateDietRecordController createDietRecord = new CreateDietRecordController();
        mappings.put("/dietRecord/createForm", createDietRecord);	// GET: 등록 form
        mappings.put("/dietRecord/create", createDietRecord);		// POST: 등록
        mappings.put("/dietRecord/detail", new DetailDietRecordController());
        mappings.put("/dietRecord/update", new UpdateDietRecordController());	// GET: form, POST: 수정
        mappings.put("/dietRecord/delete", new DeleteDietRecordController());

        logger.info("Initialized Request Mapping!");
    }

    public Controller findController(String uri) {	
    	// 주어진 uri에 대응되는 controller 객체를 찾아 반환
    	return mappings.get(uri);
    }
    
    public Map.Entry<String, Controller> findRestController(String uri) {	
    	// uri 끝부분에 parameter 포함 가능
    	for (Map.Entry<String, Controller> entry : mappings.entrySet()) {    		
    		if (uri.startsWith(entry.getKey()))  
    			return entry;		// map entry를 반환
    	}
    	return null;
    }
}
