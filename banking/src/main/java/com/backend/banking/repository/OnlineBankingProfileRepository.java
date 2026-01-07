package com.backend.banking.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.banking.model.OnlineBankingProfile;


@Repository
public interface OnlineBankingProfileRepository extends JpaRepository<OnlineBankingProfile, Integer> {

	
	OnlineBankingProfile findByUsername(String username);
	OnlineBankingProfile findById(int id);
	boolean existsByUsername(String username);

}
