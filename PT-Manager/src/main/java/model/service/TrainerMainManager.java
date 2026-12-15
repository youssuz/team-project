package model.service;

import java.sql.SQLException;
import java.util.List;

import model.dao.mybatis.MainRepository;
import model.dao.mybatis.PtContractRepository;
import model.dto.PtContractDTO;
import model.service.exception.PtContractNotFoundException;

public class TrainerMainManager {
	private static TrainerMainManager mainMan = new TrainerMainManager();
	private MainRepository mainRepo;
	private PtContractRepository contractRepo;
	
	private TrainerMainManager() {
		try {
			mainRepo = new MainRepository();
			contractRepo = new PtContractRepository();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static TrainerMainManager getInstance() {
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
}
