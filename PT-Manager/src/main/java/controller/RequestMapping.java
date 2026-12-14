package controller;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.bodyRecord.*;
import controller.dietRecord.*;
import controller.exerciseRecord.*;
import controller.ptContract.CreatePtContractController;
import controller.ptContract.DeletePtContractController;
import controller.ptContract.ListPtContractController;
import controller.ptContract.ViewPtContractController;
import controller.routine.*;
import controller.trainer.EditTrainerProfileController;
import controller.trainer.ViewMyTrainerController;
import controller.user.*;

public class RequestMapping {
private static final Logger logger = LoggerFactory.getLogger(DispatcherServlet.class);
    
    // 각 요청 uri에 대한 controller 객체를 저장할 HashMap 생성
    private Map<String, Controller> mappings = new HashMap<String, Controller>();

	// 각 uri에 대응되는 controller 객체를 생성 및 저장
    public void initMapping() {
    	mappings.put("/main/mainHome", new ForwardController("/main/mainHome.jsp"));
    	mappings.put("/main/trainerMain", new ForwardController("/main/trainerMain.jsp"));
		mappings.put("/main/memberMain", new ForwardController("/main/memberMain.jsp"));
		mappings.put("/main/ptMemberMain", new ForwardController("/main/ptMemberMain.jsp"));
		
    	mappings.put("/user/login", new LoginController());
		mappings.put("/user/register", new RegisterUserController());
		mappings.put("/user/editAccount", new UpdateUserController());
		mappings.put("/user/delete", new DeleteUserController());
		mappings.put("/user/logout", new LogoutController());
		mappings.put("/user/changePW", new ChangePasswordController());
		
		// 트레이너 프로필
		mappings.put("/trainer/viewProfile", new ViewMyTrainerController());
		mappings.put("/trainer/editProfile", new EditTrainerProfileController());
		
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
        
        // 신체 기록 관리
        mappings.put("/bodyRecord/list", new ListBodyRecordController());         // GET
        mappings.put("/bodyRecord/view", new ViewBodyRecordController());         // GET
        mappings.put("/bodyRecord/register", new RegisterBodyRecordController()); // GET: 폼, POST: 등록
        mappings.put("/bodyRecord/update", new UpdateBodyRecordController());     // GET: 폼, POST: 수정
        mappings.put("/bodyRecord/delete", new DeleteBodyRecordController());     // POST

        // 운동 루틴
        mappings.put("/routine/list", new ListRoutineController());
        mappings.put("/routine/view", new ViewRoutineController());
        mappings.put("/routine/create", new CreateRoutineController()); // GET: 폼, POST: 등록
        mappings.put("/routine/update", new UpdateRoutineController()); // GET: 폼, POST: 수정
        mappings.put("/routine/delete", new DeleteRoutineController()); // POST
        
        mappings.put("/routine/plan/create", new CreateRoutinePlanController()); // GET: 폼, POST: 등록
        mappings.put("/routine/plan/update", new UpdateRoutinePlanController()); // GET: 폼, POST: 수정
        mappings.put("/routine/plan/delete", new DeleteRoutinePlanController()); // POST
        
        // 운동 루틴 추천
        mappings.put("/routine/recommend", new RecommendRoutineController());             // GET: 폼, POST: 추천
        mappings.put("/routine/recommend/save", new ApplyRecommendedRoutineController()); // POST

        // pt 계약
        mappings.put("/ptContract/list", new ListPtContractController());
        mappings.put("/ptContract/view", new ViewPtContractController());
        mappings.put("/ptContract/create", new CreatePtContractController()); // GET: 폼, POST: 등록
//        mappings.put("/ptContract/update", new UpdatePtContractController());  // GET: 폼, POST: 수정
        mappings.put("/ptContract/delete", new DeletePtContractController()); // POST
        
        logger.info("Initialized Request Mapping!");
    }
    
	// 주어진 uri에 대응되는 controller 객체를 찾아 반환
    public Controller findController(String uri) {	
    		return mappings.get(uri);
    }
    
	// uri 끝부분에 parameter 포함 가능
    public Map.Entry<String, Controller> findRestController(String uri) {	
	    for (Map.Entry<String, Controller> entry : mappings.entrySet()) {    		
	    	if (uri.startsWith(entry.getKey()))  
	    		return entry;		// map entry를 반환
	    }
	    return null;
    }
}
