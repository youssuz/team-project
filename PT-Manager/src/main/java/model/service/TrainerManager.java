package model.service;

import model.dao.mybatis.TrainerRepository;
import model.dto.TrainerDTO;

public class TrainerManager {
	private static TrainerManager trainerMan = new TrainerManager();
	private TrainerRepository trainerRepo;
	
	private TrainerManager() {
		trainerRepo = new TrainerRepository();
	}
	
	public static TrainerManager getInstance() {
		return trainerMan;
	}
	
	public TrainerDTO findTrainer(String trainerId) {
		return trainerRepo.getTrainerById(trainerId);
	}
	
	public int updateTrainerProfile(TrainerDTO trainer) {
		return trainerRepo.updateTrainerProfile(trainer);
	}
	
	public TrainerDTO findTrainerByMemberId(String memberId) {
		return trainerRepo.getTrainerByMemberId(memberId);
	}
}
