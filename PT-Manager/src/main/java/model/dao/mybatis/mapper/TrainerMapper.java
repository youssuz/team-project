package model.dao.mybatis.mapper;

import model.dto.TrainerDTO;

public interface TrainerMapper {
	public TrainerDTO selectTrainerById(String trainerId);
	
	public int updateTrainerProfile(TrainerDTO trainer);
	
	public TrainerDTO selectTrainerByMemberId(String memberId);
}
