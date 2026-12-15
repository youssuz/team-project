package model.service;

import java.sql.Date;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.dao.jdbc.BodyRecordDAO;
import model.dao.jdbc.DietRecordDAO;
import model.dao.jdbc.ExerciseRecordDAO;
import model.dao.mybatis.MainRepository;
import model.dao.mybatis.PtContractRepository;
import model.dto.DietRecordDTO;
import model.dto.ExerciseRecordDTO;
import model.dto.PtContractDTO;package model.service;

import java.sql.Date;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.dao.jdbc.BodyRecordDAO;
import model.dao.jdbc.DietRecordDAO;
import model.dao.jdbc.ExerciseRecordDAO;
import model.dao.mybatis.MainRepository;
import model.dao.mybatis.PtContractRepository;
import model.dto.DietRecordDTO;
import model.dto.ExerciseRecordDTO;
import model.dto.PtContractDTO;
import model.dto.WeeklyBodyStatDTO;
import model.service.exception.PtContractNotFoundException;

public class MainManager {
	private static MainManager mainMan = new MainManager();
	private MainRepository mainRepo;
	private PtContractRepository contractRepo;
	
	private MainManager() {
		try {
			mainRepo = new MainRepository();
			contractRepo = new PtContractRepository();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static MainManager getInstance() {
		return mainMan;
	}
	
	public int getPtMemberCount(String trainerId) {
		return mainRepo.getPtMemberCount(trainerId);
	}
	
	// 모든 active 계약
    public List<PtContractDTO> findActiveContractList(String trainer, String memberId) throws SQLException, PtContractNotFoundException {
    	List<PtContractDTO> activeContractList = contractRepo.getAllActiveContracts(trainer, memberId);
    	if (activeContractList == null) {
    		throw new PtContractNotFoundException("현재 진행 중인 PT 계약이 없습니다.");
    	}
    	return activeContractList;
    }
    
    public int getCountWithoutAnyRoutine(String trainerId) {
    	return mainRepo.getCountWithoutAnyRoutine(trainerId);
    }
    
    public int countExpiringSoonMembers(List<PtContractDTO> activeContractList) {
    	if (activeContractList == null || activeContractList.isEmpty()) {
    		return 0;
    	}
    	
    	LocalDate today = LocalDate.now();
    	LocalDate sevenDaysLater = today.plusDays(7);
    	int expiringSoonCount = 0;
    	
    	for (PtContractDTO contract : activeContractList) {
    		LocalDate endDate = contract.getEndDate();
    		
    		if (endDate != null && !endDate.isBefore(today) && !endDate.isAfter(sevenDaysLater)) {
    			expiringSoonCount++;
    		}
    	}
    	
    	return expiringSoonCount;
    }
    
    public int getTodayIntakeCalorie(String userId) {
        Date today = Date.valueOf(LocalDate.now());
        DietRecordDAO dietDao = new DietRecordDAO();
        List<DietRecordDTO> todayRecords = dietDao.findRecords(userId, today, today);

        double totalCalorie = 0;
        if (todayRecords != null) {
            for (DietRecordDTO rec : todayRecords) {
                if (rec.getAmount() != null) {
                    totalCalorie += rec.getAmount();
                }
            }
        }
        return (int) Math.round(totalCalorie);
    }
    
    public int getTodayExerciseDuration(String userId) {
        Date today = Date.valueOf(LocalDate.now());
        ExerciseRecordDAO exerciseDao = new ExerciseRecordDAO();
        List<ExerciseRecordDTO> todayRecords = exerciseDao.findRecords(userId, today, today);

        int totalDuration = 0;

        if (todayRecords != null) {
            for (ExerciseRecordDTO rec : todayRecords) {  
            	if (rec.getDuration() != null) {
                    totalDuration += rec.getDuration();
                }
            }
        }
        
        return totalDuration;
    }
    
    public Map<String, Double> getWeeklyBodyChange(String userId) {
        LocalDate today = LocalDate.now();
        LocalDate thisWeekMonday = today.with(DayOfWeek.MONDAY);
        LocalDate lastWeekMonday = thisWeekMonday.minusWeeks(1);

        BodyRecordDAO bodyDao = new BodyRecordDAO();

        List<WeeklyBodyStatDTO> stats = bodyDao.getWeeklyBodyStats(
            userId, 
            Date.valueOf(lastWeekMonday), 
            Date.valueOf(today)
        );

        Map<String, Double> diffMap = new HashMap<>();
        if (stats == null || stats.size() < 2) {
            return diffMap;
        }

        WeeklyBodyStatDTO lastWeek = stats.get(0); 
        WeeklyBodyStatDTO thisWeek = stats.get(1);

        if (thisWeek.getAvgWeight() != null && lastWeek.getAvgWeight() != null) {
            double weightDiff = Math.round((thisWeek.getAvgWeight() - lastWeek.getAvgWeight()) * 10.0) / 10.0;
            diffMap.put("weightDiff", weightDiff);
        }
        if (thisWeek.getAvgMuscleMass() != null && lastWeek.getAvgMuscleMass() != null) {
            double muscleDiff = Math.round((thisWeek.getAvgMuscleMass() - lastWeek.getAvgMuscleMass()) * 10.0) / 10.0;
            diffMap.put("muscleDiff", muscleDiff);
        }
        if (thisWeek.getAvgBodyFatRate() != null && lastWeek.getAvgBodyFatRate() != null) {
            double fatDiff = Math.round((thisWeek.getAvgBodyFatRate() - lastWeek.getAvgBodyFatRate()) * 10.0) / 10.0;
            diffMap.put("fatDiff", fatDiff);
        }

        return diffMap;
    }
    
    public List<ExerciseRecordDTO> getRecentExerciseRecords(String userId) {
    	ExerciseRecordDAO exerciseDao = new ExerciseRecordDAO();
        List<ExerciseRecordDTO> allRecords = exerciseDao.findRecords(userId, null, null);

        if (allRecords == null || allRecords.isEmpty()) {
            return Collections.emptyList();
        }

        // 최신순으로 정렬되어 있으므로 앞에서부터 limit개만 반환
        if (allRecords.size() > 5) {
            return allRecords.subList(0, 5);
        }
        return allRecords;
    }
    
}
import model.dto.WeeklyBodyStatDTO;
import model.service.exception.PtContractNotFoundException;

public class MainManager {
	private static MainManager mainMan = new MainManager();
	private MainRepository mainRepo;
	private PtContractRepository contractRepo;
	
	private MainManager() {
		try {
			mainRepo = new MainRepository();
			contractRepo = new PtContractRepository();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static MainManager getInstance() {
		return mainMan;
	}
	
	public int getPtMemberCount(String trainerId) {
		return mainRepo.getPtMemberCount(trainerId);
	}
	
	// 모든 active 계약
    public List<PtContractDTO> findActiveContractList(String trainer, String memberId) throws SQLException, PtContractNotFoundException {
    	List<PtContractDTO> activeContractList = contractRepo.getAllActiveContracts(trainer, memberId);
    	if (activeContractList == null) {
    		throw new PtContractNotFoundException("현재 진행 중인 PT 계약이 없습니다.");
    	}
    	return activeContractList;
    }
    
    public int getCountWithoutAnyRoutine(String trainerId) {
    	return mainRepo.getCountWithoutAnyRoutine(trainerId);
    }
    
    public int countExpiringSoonMembers(List<PtContractDTO> activeContractList) {
    	if (activeContractList == null || activeContractList.isEmpty()) {
    		return 0;
    	}
    	
    	LocalDate today = LocalDate.now();
    	LocalDate sevenDaysLater = today.plusDays(7);
    	int expiringSoonCount = 0;
    	
    	for (PtContractDTO contract : activeContractList) {
    		LocalDate endDate = contract.getEndDate();
    		
    		if (endDate != null && !endDate.isBefore(today) && !endDate.isAfter(sevenDaysLater)) {
    			expiringSoonCount++;
    		}
    	}
    	
    	return expiringSoonCount;
    }
    
    public int getTodayIntakeCalorie(String userId) {
        Date today = Date.valueOf(LocalDate.now());
        DietRecordDAO dietDao = new DietRecordDAO();
        List<DietRecordDTO> todayRecords = dietDao.findRecords(userId, today, today);

        double totalCalorie = 0;
        if (todayRecords != null) {
            for (DietRecordDTO rec : todayRecords) {
                if (rec.getAmount() != null) {
                    totalCalorie += rec.getAmount();
                }
            }
        }
        return (int) Math.round(totalCalorie);
    }
    
    public int getTodayExerciseDuration(String userId) {
        Date today = Date.valueOf(LocalDate.now());
        ExerciseRecordDAO exerciseDao = new ExerciseRecordDAO();
        List<ExerciseRecordDTO> todayRecords = exerciseDao.findRecords(userId, today, today);

        int totalDuration = 0;

        if (todayRecords != null) {
            for (ExerciseRecordDTO rec : todayRecords) {  
            	if (rec.getDuration() != null) {
                    totalDuration += rec.getDuration();
                }
            }
        }
        
        return totalDuration;
    }
    
    public Map<String, Double> getWeeklyBodyChange(String userId) {
        LocalDate today = LocalDate.now();
        LocalDate thisWeekMonday = today.with(DayOfWeek.MONDAY);
        LocalDate lastWeekMonday = thisWeekMonday.minusWeeks(1);

        BodyRecordDAO bodyDao = new BodyRecordDAO();

        List<WeeklyBodyStatDTO> stats = bodyDao.getWeeklyBodyStats(
            userId, 
            Date.valueOf(lastWeekMonday), 
            Date.valueOf(today)
        );

        Map<String, Double> diffMap = new HashMap<>();
        if (stats == null || stats.size() < 2) {
            return diffMap;
        }

        WeeklyBodyStatDTO lastWeek = stats.get(0); 
        WeeklyBodyStatDTO thisWeek = stats.get(1);

        if (thisWeek.getAvgWeight() != null && lastWeek.getAvgWeight() != null) {
            double weightDiff = Math.round((thisWeek.getAvgWeight() - lastWeek.getAvgWeight()) * 10.0) / 10.0;
            diffMap.put("weightDiff", weightDiff);
        }
        if (thisWeek.getAvgMuscleMass() != null && lastWeek.getAvgMuscleMass() != null) {
            double muscleDiff = Math.round((thisWeek.getAvgMuscleMass() - lastWeek.getAvgMuscleMass()) * 10.0) / 10.0;
            diffMap.put("muscleDiff", muscleDiff);
        }
        if (thisWeek.getAvgBodyFatRate() != null && lastWeek.getAvgBodyFatRate() != null) {
            double fatDiff = Math.round((thisWeek.getAvgBodyFatRate() - lastWeek.getAvgBodyFatRate()) * 10.0) / 10.0;
            diffMap.put("fatDiff", fatDiff);
        }

        return diffMap;
    }
    
    public List<ExerciseRecordDTO> getRecentExerciseRecords(String userId) {
    	ExerciseRecordDAO exerciseDao = new ExerciseRecordDAO();
        List<ExerciseRecordDTO> allRecords = exerciseDao.findRecords(userId, null, null);

        if (allRecords == null || allRecords.isEmpty()) {
            return Collections.emptyList();
        }

        // 최신순으로 정렬되어 있으므로 앞에서부터 limit개만 반환
        if (allRecords.size() > 5) {
            return allRecords.subList(0, 5);
        }
        return allRecords;
    }
    
}